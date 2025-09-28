# todo-app (Spring Boot + Thymeleaf)

業務用ToDoアプリのサンプル。検索/ページング/ソート、期限色分け、状態バッジ、入力バリデーション、120件シード（dev限定）を含みます。

## 機能
- ToDoの登録/編集/削除
- 検索（件名・説明、部分一致、大文字小文字無視）
- ページング・ソート
- 期限の色分け・状態バッジ
- 入力エラー時のプルダウン復元

## 動かし方
```bash
git clone https://github.com/<your-org-or-user>/todo-app.git
cd todo-app
cp src/main/resources/application.yml.template src/main/resources/application.yml
./gradlew bootRun
