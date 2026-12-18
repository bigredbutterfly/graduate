from langchain_openai import ChatOpenAI

# 1. 创建LLM实例
llm = ChatOpenAI(model="deepseek-chat")

# 2. 直接调用
response = llm.invoke("用一句话介绍Python")

# 3. 打印结果
print(response.content)