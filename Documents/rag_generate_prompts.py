"""
Sinh Prompt có gắn ngữ cảnh truy xuất (RAG Context) từ Documents/Business-Rules.md
để phục vụ Giai đoạn 5 (Gen AI + RAG sinh Test Plan và Test Case).
"""

import os
from rag_retriever import load_rule_chunks, retrieve_top_k

OUT_PATH = os.path.join(
    os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
    "AI-Evidence",
    "RAG-Context-Log.md",
)


def main():
    chunks = load_rule_chunks()
    tasks = [
        (
            "Test Plan & Quy tắc nghiệp vụ tổng thể",
            "tối đa 8 sản phẩm giá lớn hơn 0 phân quyền admin đăng ký đăng nhập giỏ hàng tồn kho",
            8,
        ),
        (
            "Test Case Đăng ký & Đăng nhập",
            "đăng ký họ tên email trùng mật khẩu ký tự đặc biệt xác nhận đăng nhập chuyển hướng",
            5,
        ),
        (
            "Test Case CRUD Sản phẩm & Giỏ hàng",
            "thêm sửa xóa sản phẩm trùng mã giá bằng 0 vượt quá 8 tồn kho giỏ hàng tổng tiền",
            7,
        ),
    ]

    lines = [
        "# Nhật ký Truy xuất Tài liệu RAG (Retrieval Log)",
        "",
        f"- **Nguồn tri thức:** `Documents/Business-Rules.md` ({len(chunks)} chunks quy tắc `BR-01` đến `BR-13`)",
        "- **Thuật toán truy xuất:** Chunking theo mã quy tắc `BR-xx` + tính điểm tương đồng TF-IDF (`Documents/rag_retriever.py`)",
        "",
    ]

    for task_name, query, k in tasks:
        results = retrieve_top_k(query, chunks, k=k)
        lines.append(f"## Tác vụ: {task_name}")
        lines.append(f"- **Query truy vấn:** `{query}`")
        lines.append(f"- **Top-{k} quy tắc truy xuất được:**")
        for title, body, score in results:
            lines.append(f"  - `Score={score}` — **{title}**")
        lines.append("")
        lines.append("### Ngữ cảnh (Retrieved Context) đưa vào Prompt AI:")
        lines.append("```markdown")
        for _, body, _ in results:
            lines.append(body)
        lines.append("```")
        lines.append("")

    os.makedirs(os.path.dirname(OUT_PATH), exist_ok=True)
    with open(OUT_PATH, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    print(f"Đã ghi log truy xuất RAG tại: {OUT_PATH}")


if __name__ == "__main__":
    main()
