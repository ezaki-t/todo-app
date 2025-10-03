# 業務用 ToDo アプリ

Spring Boot + Thymeleaf で作成したシンプルな ToDo 管理アプリです。  
タスク登録・検索・編集・削除といった基本機能を備えており、業務内での利用やサンプル実装に活用できます。

---

## 実行環境

- **Java 21**（推奨。17 以上でも可）
- **Gradle (Wrapper 同梱済み)**  
  → `./gradlew` が同梱されているので、追加インストールは不要です  
- **データベース**  
  - 標準では **H2 Database (組み込み型)** を利用  
  - 外部 DB を利用する場合は `application.properties` を調整してください

---

## 起動方法

### 通常時
```bash
./gradlew bootRun
```
→ [http://localhost:8080/tasks](http://localhost:8080/tasks) で利用可能です。

### 開発用（ダミーデータ投入付き）
```bash
./gradlew bootRun --args='--spring.profiles.active=dev'
```
→ 起動後、ツールバーの「120件投入」ボタンで一覧にテストデータを登録できます。

---

## アプリでできること

- タスクの登録・編集・削除
- 件名・説明での検索
- ページング表示（大量データ対応）
- 期限に応じた色分け表示
- 優先度（高・中・低）・状態（未着手/対応中/完了）の管理

---

## 今後追加できる内容（例）

- ユーザーごとの認証・ログイン機能
- 完了タスクの自動アーカイブ
- タグ・カテゴリによる分類
- CSV エクスポート／インポート機能

---

## QA（開発中に出た主なエラーと解決方法）

- **Q. 検索機能を追加したら起動時にエラーが出る**  
  ```
  Parameter 1 of function 'upper()' has type 'STRING', but argument is of type 'java.lang.String' mapped to 'CLOB'
  ```
  → `findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase` を定義したときにエラー発生。  
    **対策**: `@Query` を使い `CAST` を明示して CLOB を文字列に変換するよう修正。

---

- **Q. 新規登録画面でバリデーションエラーになるとプルダウンが消える**  
  → `@NotNull` などでエラーが出た際に、再表示用の `priorities` / `statuses` を `Controller` 側で再セットするように修正。

---

- **Q. 一覧画面の期限色分けで Thymeleaf のパースエラーが出る**  
  ```
  org.thymeleaf.exceptions.TemplateProcessingException: Could not parse as expression
  ```
  → 三項演算子のネストが崩れていたのが原因。  
    **対策**: `th:with="today=...` を分けて、条件式をシンプルに整理。

---

- **Q. ダミーデータ 120件投入後に画面が崩れる**  
  → テンプレートで `td` 構成が重複していたため、HTML の列数が不一致。  
    **対策**: `tasks/list.html` を整理して列数を揃えた。

---

📌 **注意**  
- 本アプリは社内向けのサンプルです。  
- 公開用に利用する場合は認証・権限管理などを必ず追加してください。  
