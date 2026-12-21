# WOODFURNI — Báo cáo tóm tắt Code Coverage & Secret Scanning

**Ngày chạy:** 21/12/2026 · **Commit:** `2ef4e63` (main)

---

## 1. Cấu hình đã thêm

| Thành phần | Cấu hình | File |
|---|---|---|
| Backend | `jacoco-maven-plugin 0.8.13` — `prepare-agent` + `report` (phase `test`); `${argLine}` được truyền vào `maven-surefire-plugin` để giữ cờ `-Dnet.bytebuddy.experimental=true` (Java 23) | `backend/furniture-api/pom.xml` |
| Customer SPA | `@vitest/coverage-v8 ^1.6.0`, script `npm run test:coverage`, provider v8, reporter `text/html/json/lcov` | `frontend/customer-app/vite.config.js`, `package.json` |
| Admin SPA | Tương tự customer app | `frontend/admin-app/vite.config.js`, `package.json` |

> JaCoCo 0.8.13 được dùng thay vì 0.8.10 vì phiên bản cũ không instrument được mock class major 67 (Java 23) của Mockito.

---

## 2. Kết quả Code Coverage

### 2.1. Backend (Spring Boot — JaCoCo)

| Chỉ số | Covered | Tổng | Tỷ lệ |
|---|---:|---:|---:|
| Instructions | 9.146 | 74.272 | **12.3 %** |
| Branches | 313 | 8.732 | **3.6 %** |
| Complexity | 945 | 8.653 | **10.9 %** |

- 319 lớp được đo · 65 test case, **0 fail / 0 error** (JUnit 5 + Mockito + Flapdoodle).
- Báo cáo HTML: `backend/furniture-api/target/site/jacoco/index.html`
- Dữ liệu thô: `docs/testing/coverage/backend-jacoco.csv`, `backend-jacoco.xml`

### 2.2. Frontend (Vitest + V8)

| App | Statements | Branches | Functions | Test files |
|---|---:|---:|---:|---:|
| `customer-app` | **65.7 %** (922/1.404) | **75.3 %** (73/97) | **45.0 %** (27/60) | 3 |
| `admin-app` | **48.8 %** (1.527/3.132) | **58.6 %** (99/169) | **20.1 %** (33/164) | 2 |

- Báo cáo HTML: `frontend/<app>/coverage/index.html`
- Dữ liệu thô: `docs/testing/coverage/customer-coverage.json`, `admin-coverage.json`

> Độ phủ thấp là do phạm vi test hiện tại chỉ tập trung vào service/context được chọn; phần lớn controller, page và tiện ích chưa có test. Đây là điểm cần bổ sung ở các đợt sau (mục tiêu đề xuất ≥ 60 % statements cho FE, ≥ 30 % instructions cho BE).

---

## 3. Quét secret bằng Gitleaks

**Công cụ:** gitleaks v8.30.1 (tải trực tiếp bản phát hành chính thức vì `winget install` bị từ chối trong phiên administrator).

| Phạm vi | Kết quả |
|---|---|
| `gitleaks git .` — toàn bộ lịch sử git | **206 commit / 3,15 MB được quét — không phát hiện secret (`no leaks found`)** |
| `gitleaks dir .` — thư mục làm việc hiện tại (kể cả file chưa commit) | **22,03 MB được quét — không phát hiện secret** |

---

## 4. Cách chạy lại

```powershell
# Backend
cd backend/furniture-api
mvn test
# → target/site/jacoco/index.html

# Frontend
cd frontend/customer-app && npm run test:coverage
cd frontend/admin-app && npm run test:coverage
# → coverage/index.html

# Gitleaks (đã giải nén tại $env:TEMP\gitleaks-bin)
cd ../..   # về root woodfurni/
& "$env:TEMP\gitleaks-bin\gitleaks.exe" git . --report-format json --report-path gitleaks-report.json --redact
& "$env:TEMP\gitleaks-bin\gitleaks.exe" dir . --report-format json --report-path gitleaks-dir-report.json --redact
```

---

## 5. Ghi chú

- Các thư mục `frontend/*/coverage/`, `backend/furniture-api/target/` và `docs/testing/coverage/` đã/được đưa vào `.gitignore` — chỉ giữ báo cáo tóm tắt này trong repo.
- File `.env` thật của docker/frontend **không** nằm trong git history (đã kiểm tra bằng gitleaks) nhưng vẫn là dữ liệu nhạy cảm — không đính kèm khi nộp bài.
