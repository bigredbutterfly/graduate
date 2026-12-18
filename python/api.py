import os
import shutil  # 用于物理删除文件夹
import gc  # 用于强制垃圾回收，释放文件占用锁
from pathlib import Path
from operator import itemgetter
from datetime import datetime

import uvicorn
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

# LangChain 相关导入
from langchain_core.prompts import PromptTemplate
from langchain_core.output_parsers import StrOutputParser
from langchain_core.runnables import RunnablePassthrough
from langchain_huggingface import HuggingFaceEmbeddings
from langchain_openai import ChatOpenAI
from langchain_chroma import Chroma
from langchain_community.document_loaders import TextLoader, DirectoryLoader
from langchain_text_splitters import RecursiveCharacterTextSplitter

# --- 0. 环境变量与 API Key 配置 ---
# 直接硬编码你的 DeepSeek Key
# OPENAI_API_KEY is read from the environment
os.environ["OPENAI_API_BASE"] = "https://api.deepseek.com/v1"  # DeepSeek 标准 API 地址

os.environ["USER_AGENT"] = "my-rag-app"
os.environ["LANGCHAIN_TRACING_V2"] = "false"
os.environ["POSTHOG_DISABLED"] = "1"

app = FastAPI(title="RAG 知识库 API")

# --- 1. 全局配置与资源路径 ---
KNOWLEDGE_DIR = Path("my_knowledge")
KNOWLEDGE_DIR.mkdir(exist_ok=True)
CHROMA_DIR = "./chroma_v3"

# 初始化模型
llm = ChatOpenAI(model="deepseek-chat")
# 请确保该路径在你的机器上是正确的
embedding_model = HuggingFaceEmbeddings(model_name=r"D:\bysj\rag_student\python\my_embedding\BAAI\bge-large-zh-v1___5")
text_splitter = RecursiveCharacterTextSplitter(chunk_size=500, chunk_overlap=100)

prompt_template = PromptTemplate.from_template("""你是一个严谨的RAG助手
请根据一下提供的上下文来回答学习
如果上下文学习不足以回答问题，请直接说“根据提供的信息无法回答”，并且输出给你的上下文
如果回答时用了上下文中的信息，在回答后输出使用了哪些上下文呢
上下文信息是{context}
——————————————————
问题是{question}""")

# 全局变量控制句柄
vector_store = None
retriever = None
chain = None


def init_rag_chain():
    """初始化或重置 RAG 核心链，重新绑定检索器"""
    global vector_store, retriever, chain
    # 加载持久化目录
    vector_store = Chroma(embedding_function=embedding_model, persist_directory=CHROMA_DIR)
    retriever = vector_store.as_retriever(search_kwargs={"k": 5})

    # 编排链
    chain = (
            {"question": RunnablePassthrough()}
            | RunnablePassthrough.assign(context=itemgetter("question") | retriever)
            | prompt_template
            | llm
            | StrOutputParser()
    )


# 启动服务时进行第一次初始化
init_rag_chain()


# --- 2. 数据模型 ---
class QueryRequest(BaseModel):
    question: str


class AdminPushRequest(BaseModel):
    title: str
    content: str


# --- 3. 接口路由 ---

@app.post("/ask")
async def ask(request: QueryRequest):
    """接口1：用户询问"""
    try:
        if chain is None:
            return {"answer": "知识库尚未初始化，请先上传资料并训练。"}
        return {"answer": chain.invoke(request.question)}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/admin/push")
async def admin_push(request: AdminPushRequest):
    """接口2：增量推送内容"""
    try:
        # 1. 保存为本地 txt 文件，留作备份和后续重训
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        file_name = f"{request.title}_{timestamp}.txt"
        file_path = KNOWLEDGE_DIR / file_name
        with open(file_path, "w", encoding="utf-8") as f:
            f.write(request.content)

        # 2. 直接添加进当前的向量库
        loader = TextLoader(str(file_path), encoding="utf-8")
        split_docs = text_splitter.split_documents(loader.load())
        vector_store.add_documents(split_docs)

        return {"status": "success", "file_saved": file_name, "chunks_added": len(split_docs)}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/admin/train")
async def admin_train():
    """接口3：全局重训（物理删除旧库并扫描 my_knowledge 文件夹）"""
    try:
        global vector_store, retriever, chain

        # 1. 加载 my_knowledge 文件夹下所有文件
        loader = DirectoryLoader(
            str(KNOWLEDGE_DIR),
            glob="**/*.txt",
            loader_cls=TextLoader,
            loader_kwargs={'encoding': 'utf-8'}
        )
        docs = loader.load()
        if not docs:
            return {"status": "warning", "message": "知识库文件夹为空，没有可训练的文件"}

        split_docs = text_splitter.split_documents(docs)

        # 2. 彻底释放旧库的文件占用
        vector_store = None
        retriever = None
        chain = None
        gc.collect()  # 强制回收，确保 SQLite 句柄关闭

        # 3. 物理删除 chroma_v3 文件夹
        if os.path.exists(CHROMA_DIR):
            shutil.rmtree(CHROMA_DIR, ignore_errors=True)
            print(f"[{datetime.now()}] 旧向量库文件夹已清理")

        # 4. 重新从文档创建新库
        vector_store = Chroma.from_documents(
            documents=split_docs,
            embedding=embedding_model,
            persist_directory=CHROMA_DIR
        )

        # 5. 重新挂载链
        init_rag_chain()

        return {
            "status": "success",
            "message": "向量库重构完成",
            "files_processed": len(docs),
            "total_chunks": len(split_docs)
        }
    except Exception as e:
        print(f"Error during training: {e}")
        raise HTTPException(status_code=500, detail=str(e))


if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=5000)