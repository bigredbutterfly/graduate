from modelscope import snapshot_download

model_dir = snapshot_download(
    model_id='BAAI/bge-large-zh-v1.5',
    cache_dir=r"D:\bysj\rag_student\python\my_embedding"
)

