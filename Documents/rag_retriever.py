"""
Công cụ truy xuất tri thức RAG (Retrieval-Augmented Generation) đơn giản cho Laptop Store.
Đọc tài liệu nguồn Documents/Business-Rules.md, tách chunk theo từng mã quy tắc BR-xx,
tính điểm tương đồng TF-IDF / từ khóa và trả về các đoạn quy tắc liên quan nhất để đưa vào Prompt AI.
"""

import math
import os
import re
from collections import Counter
from typing import List, Tuple

RULES_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "Business-Rules.md")


def load_rule_chunks(path: str = RULES_PATH) -> List[Tuple[str, str]]:
    with open(path, "r", encoding="utf-8") as f:
        content = f.read()

    pattern = re.compile(r"(- \*\*BR-\d+[^*]*\*\*.*?)(?=\n- \*\*BR-\d+|\n---|\Z)", re.DOTALL)
    chunks = []
    for match in pattern.finditer(content):
        block = match.group(1).strip()
        header_match = re.match(r"- \*\*(BR-\d+[^*]*)\*\*", block)
        title = header_match.group(1).strip() if header_match else "Rule"
        chunks.append((title, block))
    return chunks


def tokenize(text: str) -> List[str]:
    return re.findall(r"[a-zA-Z0-9À-ỹ_]+", text.lower())


def retrieve_top_k(query: str, chunks: List[Tuple[str, str]], k: int = 4) -> List[Tuple[str, str, float]]:
    q_tokens = tokenize(query)
    if not q_tokens or not chunks:
        return []

    docs_tokens = [tokenize(title + " " + body) for title, body in chunks]
    num_docs = len(docs_tokens)
    df = Counter()
    for doc in docs_tokens:
        for term in set(doc):
            df[term] += 1

    scored = []
    for (title, body), doc_toks in zip(chunks, docs_tokens):
        tf = Counter(doc_toks)
        doc_len = max(len(doc_toks), 1)
        score = 0.0
        for term in q_tokens:
            if tf[term] > 0:
                idf = math.log((num_docs + 1) / (df[term] + 1)) + 1.0
                score += (tf[term] / doc_len) * idf
        if score > 0:
            scored.append((title, body, round(score, 4)))

    scored.sort(key=lambda item: item[2], reverse=True)
    return scored[:k]


if __name__ == "__main__":
    all_chunks = load_rule_chunks()
    print(f"Đã nạp {len(all_chunks)} Business Rule chunks từ Business-Rules.md\n")

    queries = [
        "thêm sửa xóa sản phẩm giới hạn 8 giá bán tồn kho admin",
        "đăng ký email trùng mật khẩu ký tự đặc biệt xác nhận",
        "đăng nhập sai mật khẩu tài khoản không tồn tại chuyển hướng",
        "giỏ hàng số lượng vượt quá tồn kho tổng tiền",
    ]

    for q in queries:
        print(f"=== QUERY: {q} ===")
        results = retrieve_top_k(q, all_chunks, k=3)
        for title, body, score in results:
            print(f"[Score={score}] {title}")
        print()
