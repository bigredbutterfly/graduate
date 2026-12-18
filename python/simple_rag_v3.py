from operator import itemgetter
from pathlib import Path

from langchain_core.prompts import PromptTemplate
from langchain_core.output_parsers import StrOutputParser
from langchain_core.runnables import RunnablePassthrough, RunnableParallel
from langchain_community.document_loaders import DirectoryLoader, TextLoader
from langchain_text_splitters import RecursiveCharacterTextSplitter
from langchain_huggingface import HuggingFaceEmbeddings
from langchain_openai import ChatOpenAI
from langchain_chroma import Chroma

#1.设置模型
llm = ChatOpenAI(model="deepseek-chat")
# embedding_model = HuggingFaceEmbeddings(model_name=r"D:\bysj\rag_student\python\my_embedding\bge-large-zh-v1___5")
embedding_model = HuggingFaceEmbeddings(model_name=r"D:\bysj\rag_student\python\my_embedding\BAAI\bge-large-zh-v1___5")

#2.设置数据处理（加载，分块，存储，检索）
# 加载
file_dir = Path("my_knowledge")
# 分块 chunk_size是最多多少字,chunk_overlap是滑动窗口，可以重叠多少
text_splitter = RecursiveCharacterTextSplitter(chunk_size=500,chunk_overlap=100)
# 存储
vector_store = Chroma(embedding_function=embedding_model,persist_directory="./chroma_v3")
# 检索
retriever = vector_store.as_retriever(search_kwargs={"k":5})
prompt_template = PromptTemplate.from_template("""你是一个严谨的RAG助手
请根据一下提供的上下文来回答学习
如果上下文学习不足以回答问题，请直接说“根据提供的信息无法回答”，并且输出给你的上下文
如果回答时用了上下文中的信息，在回答后输出使用了哪些上下文呢
上下文信息是{context}
——————————————————
问题是{question}""")

#3.编排“链”
chain ={"question" : RunnablePassthrough()} | RunnablePassthrough.assign(context = itemgetter("question") | retriever) | prompt_template | llm | StrOutputParser()

if __name__ == '__main__':
    # 4.初始化知识库
    docs = DirectoryLoader(
        str(file_dir),
        loader_cls=TextLoader,
        loader_kwargs={'encoding': 'utf-8'}
    ).load()
    docs = text_splitter.split_documents(docs)  # 读取
    vector_store.add_documents(docs)  # 存储

    print(chain.invoke("大一第二学期想申请转专业，需要满足哪些基本条件，申请流程有什么要求？"))