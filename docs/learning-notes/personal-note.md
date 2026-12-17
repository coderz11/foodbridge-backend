# FoodBridge 開発・学習ノート（Personal Note）

日々の開発で「何を実装したか」「どこでつまずき、どう原因を切り分けて解決したか」「何を本質的に理解できたか」をステップごとに記録するドキュメント。

---

## Day 3 〜 Day 5：環境復旧・振り返り・マッチング戦略（Strategyパターン）の実装

### 1. 具体的にやったこと
- **Day 3 仕上げ（環境構築・DB接続）：** `docker-compose.yml`（PostgreSQL 16）と `src/main/resources/application.properties` を作成し、Spring Boot と PostgreSQL を接続して全テスト（`./mvnw test`）を通過させ、PR を `main` にマージした。
- **Day 4（振り返り・設計整理）：** Day 1〜3 で作成した `Enum`・リッチドメインモデル・防御的コピーの設計意図を言語化し整理した。
- **Day 5（マッチング戦略の実装）：**
  - `MatchingCriteria`（`Record`）：受取側の条件（NGアレルゲン・距離・希望受取時間・評価基準時刻）を不変オブジェクトとして定義。
  - `MatchingStrategy`（`Interface`）：マッチングスコア（0.0〜100.0）計算の共通インターフェースを定義。
  - `ExpirationUrgencyStrategy`：消費期限の近さを最優先する戦略を実装。
  - `CompositeMatchingStrategy`：アレルゲン一致時の即除外（0.0点）＋期限・距離・受取時間帯を総合評価する戦略を実装。
  - `MatchingStrategyTest`：境界値（期限切れ、アレルゲン競合、受取時間外、予約済みステータス）を網羅する単体テストを作成し、PR をマージした。

---

### 2. つまずいた点・原因の切り分け（「最初は〇〇だと思ったが、実は△△だった」）

#### ケース①：Codespace 再作成後のテスト失敗（`Failed to load ApplicationContext`）
- **最初の見立て（思い込み）：**
  Codespace を作り直したことで、単に「起動していた PostgreSQL のコンテナが停止しているだけ」だと思った。
- **実際の原因：**
  コンテナが止まっているだけでなく、そもそもリポジトリ内に **`docker-compose.yml` 自体が存在せず、`application.properties` にも DB の接続先設定（URL・ユーザー名・パスワード）がまだ書かれていなかった**。`pom.xml` に PostgreSQL ドライバだけが入っていたため、Spring Boot が起動時に接続先を見つけられずエラーになっていた。
- **解決方法：**
  `docker-compose.yml` を新規作成して PostgreSQL コンテナを起動し、`application.properties` に接続情報と `ddl-auto=update` を記述して解決した。

#### ケース②：PR マージ後も GitHub 上に Issue #5 が残っていた
- **最初の見立て：**
  PR をマージすれば、紐づく Issue も自動的にクローズされると思っていた。
- **実際の原因：**
  PR の説明文に `Closes #5` というキーワードが入っていなかったため、GitHub が自動クローズの連携を行わなかった。
- **解決方法：**
  `gh issue close 5` で手動クローズし、Day 5 以降は PR 本文に `Closes #<Issue番号>` を必ず含める運用に改善した。

#### ケース③：テストコンパイル時の `cannot find symbol: variable SOY`
- **最初の見立て：**
  テストコードの書き方やインポートのミスかと思った。
- **実際の原因：**
  `Allergen`（`Enum`）に定義されていたのは特定原材料ベース（`MILK`, `WHEAT` など）であり、`SOY` という定数が存在しなかった。
- **解決方法：**
  `Allergen.java` の定義を確認し、特定原材料に準ずる品目として `SOY("大豆")` を `Allergen` Enum に追加して解決。**「もし文字列（String）で書いていたらコンパイルが通り、実行時の重大バグになっていた」**という `Enum` の恩恵を実体験した。

---

### 3. 本質的に理解できたこと（学びの整理）
- **型の安全性（`Enum`）：** 取り得る値をコンパイル時に限定することで、スペルミスや存在しない値によるデータ不整合を事前に防げる。
- **カプセル化とリッチドメインモデル：** 状態遷移ルールを Service ではなく `FoodItem` 自身に持たせることで、どこから呼ばれても不正な状態変更を100%防げる。
- **業務リスクと不変性（防御的コピー）：** アレルギー情報を不変コレクション（`Set.copyOf` / `Collections.unmodifiableSet`）で守ることは、現場の「誤食事故」をシステム構造レベルで防ぐ意味がある。
- **Strategy パターン（`Interface`）と時刻の外部注入：** 計算ロジックを `Interface` で切り離すことで、既存コードを壊さずに新しい評価ルールを追加できる。また、評価基準時刻（`evaluatedAt`）を引数で渡すことで、現在時刻に左右されない正確な境界値テストが書ける。
