# Quy trình làm việc với Git

Để tránh lỗi và đảm bảo code đồng bộ, mọi người làm theo 2 bước chính sau:

---
## 1. Kiểm tra `main` có gì thay đổi không
Trước tiên, luôn kiểm tra xem nhánh `main` trên GitHub có commit mới không:

```bash
git fetch origin
git log origin/main --pretty=format:"%h %ad %s" --date=iso -n 3
```
Nếu bạn đã **code xong chức năng hiện tại** và **push code** thì hãy cập nhật phiên bản mới nhất (nếu có):

**Lưu ý:** Sẽ làm mất code mà bạn chưa push.

```bash
git reset --hard origin/main
git clean -fd

```

## 2. Push code lên GitHub

Hãy commit thường xuyên để lưu lại quá trình. Tốt nhất là mỗi mục/thay đổi/chức năng nên có 1 commit riêng. Chia nhỏ, tránh gom quá nhiều thay đổi trong 1 commit. Rất khó review code.

Có thể commit nhiều lần, và push 1 lần vào cuối buổi - nó sẽ tự động gom hết commit chưa push.

```bash
git add .
git commit -m "OK- 
```
Nếu code đang có bug:
```bash
git add .
git commit -m "Bug- 
```
Kết thúc quá trình code:
```
git push
```
Nếu không push được thì xài:
```
git push -f
```

---

**Bổ sung (nếu cần)**

- Kiểm tra branch đang đứng hiện tại. Đảm bảo đứng đúng branch để push code đúng branch:
```
git branch
```
- Chuyển nếu đứng sai branch:
```
git checkout tênbranchcủabạn
```
- Quay lại code commit cũ:
```
git reset --hard <commit-hash>
```
  *Ví dụ: git reset --hard 99003c64*

