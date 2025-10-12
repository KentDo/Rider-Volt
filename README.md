# Quy trình làm việc với Git

Để tránh lỗi và đảm bảo code đồng bộ, mọi người làm theo 2 bước chính sau:

---

## 1. Cập nhật code từ `main` trước khi coding

Trước khi bắt đầu code, hãy reset nhánh local về `main` mới nhất để tránh file thừa:

```bash
git fetch origin
git reset --hard origin/main
git clean -fd
```

## 2. Push code lên GitHub

Sau khi code xong:

```bash
git add .
git commit -m "
```

```
git push
```
Nếu không push được thì xài:
```
git push -f
```


---

**Bổ sung (nếu cần)**

Kiểm tra branch đang đứng hiện tại. Đảm bảo đứng đúng branch để push code đúng branch:
```
git branch
```
Chuyển nếu đứng sai branch:
```
git checkout tênbranchcủabạn
```
