# 配当管理アプリ　設計書

- 作成日：2026-12-09
- 状態：検討中！！！

## 1. 概要

- 日本株の保有銘柄・ウォッチリストの配当を管理するWebアプリ
- 個人利用を前提として、広く展開する予定はなし。（株価表示のライセンス費用問題）

## 2. 要件

### 2.1 機能要件
| # | 機能 | 概要 |
|---|---|---|
| F1 | 保有銘柄の管理 | 銘柄コード・保有株数の登録/更新/削除 |
| F2 | ウォッチリスト管理 | まだ保有していない監視銘柄の登録/削除、保有銘柄への移動 |
| F3 | 配当予想の保持 | 決算短信などで調査した予想DPSを保持 |
| F4 | 配当実績の取得 | EDINET有価証券報告書から前期実績の取得（EDINET APIを利用） |
| F5 | 年間配当見込み試算 | 保有株数 × 予想DPSの合計を表示 |
| F6 | 入金予定・支払月のカバー率 | 月別の入金見込額および支払月の偏り・空白月の可視化 |
| F7 | 利回り表示 | 株価に対する予想利回り（株価の取得は個人利用の範囲に留める） |
| F8 | 出典表示 | EDINET（PDL1.0）の出典・編集注記、予想の出典、免責の表示 |

### 2.2 非機能要件・制約事項

- あくまでも個人利用の範疇を超えない。
- デモ版を公開する場合は株価を表示しない。
- EDINETからのデータ取得はAPI経由のみとする。（スクレイピングは禁止）
- 予想データは「目安」であり保証ではないことを明示する。

## 3. 技術選定
| 項目 | 採用 | 採用理由 / 代替案 |
|---|---|---|
| 言語 | Kotlin | Javaからのステップアップ |
| フレームワーク | Spring Boot 4.2.x | 業務経験あり |
| DB | H2 | 小さく始めてPostgreSQLへ移行検討 |
| フロント | React + Vite + TypeScript | 興味があった |
| ビルド | Gradle | Spring Boot標準 |
| EDINET取得 | 未決定 | 登録時に取得 / 定期バッチ / 手動 |

## 4. アーキテクチャ

レイヤード構成（依存は上から下への一方向）。

```
api        RESTコントローラ、DTO
service    業務ロジック（配当計算、EDINET取得の統括）
domain     エンティティ、値オブジェクト
repository Spring Data JPA
edinet     EDINET APIクライアント、XBRL-CSV解析
```

- EDINET連携は `edinet` パッケージに隔離し、業務ロジックから直接HTTPを叩かない
- 株価取得はインターフェース化し、取得元を差し替え可能にする

## 5. データモデル

### holdings（保有銘柄）

| カラム | 型 | 説明 |
|---|---|---|
| id | BIGINT PK | |
| code | VARCHAR(4) UNIQUE | 証券コード |
| name | VARCHAR(100) | 銘柄名 |
| shares | INT | 保有株数 |
| manual_dps | DECIMAL NULL | 手動上書き用DPS（NULLなら予想を使う） |
| price / priced_at | DECIMAL / TIMESTAMP | 直近株価と取得時刻 |

### watch_items（ウォッチリスト）

holdings とほぼ同形（shares なし）。

### 配当情報（実績は別テーブル、予想は埋め込み）

予想： forecast_dps, interim_dps, final_dps, next_record_date, ex_date,
interim_payment_date/estimate, final_payment_date/estimate, source_url, researched_at

実績（EDINET）： actual_dps, actual_interim_dps, actual_final_dps,
actual_fiscal_end, actual_pay_months, actual_doc_url, actual_note

## 6. API設計（案）

| メソッド | パス | 説明 |
|---|---|---|
| GET | /api/holdings | 保有一覧（予想・実績・年間見込み付き） |
| POST | /api/holdings | 保有追加（EDINET実績も取得） |
| PUT | /api/holdings/{id} | 株数・手動DPSの更新 |
| DELETE | /api/holdings/{id} | 保有削除 |
| POST | /api/holdings/{id}/refresh-actuals | EDINET実績の再取得 |
| GET/POST/DELETE | /api/watch-items | ウォッチリスト操作 |
| POST | /api/dividends/forecasts | 調査済み予想データの保存（コード指定） |

## 7. EDINET連携設計

- 対象書類： 有価証券報告書（docType 120）。半期報告書（160）は中間実績の補完に使うか
- 検索窓： 決算月+2ヶ月から75日間（提出期限は決算後3ヶ月以内）
- 取得： 書類一覧API → XBRL-CSV（type=5、UTF-16 TSV）を解析
- 抽出要素：
  - `DividendPaidPerShareSummaryOfBusinessResults`（年間DPS、当期）
  - `InterimDividendPaidPerShareSummaryOfBusinessResults`（中間DPS。要素IDが年間と前方一致するため先に判定）
  - `DividendsOfSurplus` 行（決議日・DPS）
  - `DividendPolicyTextBlock`（「基準日は毎年X月Y日」から権利確定日）
- 支払月： 基準月+3ヶ月で推定（積水ハウスのように+2ヶ月末払いの例外あり。正確な支払日は予想側データで補う）
- キャッシュ： 取得結果はDBに保存し、再取得は明示操作時のみ（API負荷配慮）
- 株式分割： 実績が分割前基準の場合は注記を付け、換算後DPSを併記するか


## 8. 画面設計（案）

- 保有タブ： 銘柄カード（予想DPS・実績DPS・年間見込み・権利確定日・支払月）
- ウォッチタブ： 利回り順表示
- 入金予定タブ： 12ヶ月の入金見込み
- カバレッジ： 支払月の充足/空白マトリクス
- 出典ダイアログ： EDINET表記、予想出典、免責

## 9. 運用・デプロイ（案）

- ローカル実行が基本（`./gradlew bootRun`）
- デモ公開する場合は GitHub Pages（静的、サンプルデータ、株価なし）
- EDINET APIキーは環境変数で渡し、リポジトリに含めない
- 実保有データは `seed.local.json`（Git管理外）に分離

## 10. 決定ログ

| 日付 | 決定 | 理由 |
|---|---|---|
| 2026-12-09 | Spring Boot 4.2.0で開始| 3.5系のOSSサポートが2026-06-30で終了したため |
| 2026-12-09 | DBはH2で開始| 小さく始めてPostgreSQLへ移行を検討 |
| 2026-12-09 | 配当実績は別テーブル、予想は埋め込み | 実績は決算期ごとに履歴が増えるため。予想は最新1件で足りる |