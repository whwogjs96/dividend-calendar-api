# dividend-calendar-api

국내 주식의 과거 배당 공시 데이터를 수집·가공하여,
사용자가 선택한 종목의 예상 배당금을 계산하는 Spring Boot 기반 API 서버입니다.

초기 MVP에서는 배당캘린더 기능을 제외하고,
`회사 검색 -> 관심 종목 추가 -> 보유 주수 입력 -> 예상 배당금 계산` 흐름에 집중합니다.

## Overview

`dividend-calendar-api`는 국내 주식 배당금 계산 서비스의 백엔드 서버입니다.

이 서버는 KRX 상장종목정보와 Open DART 공시 데이터를 조합해 회사 정보와 배당 관련 이력을 관리하고,
사용자가 조회한 종목에 대해서만 필요한 배당 데이터를 수집·저장합니다.

클라이언트는 저장된 데이터를 기반으로 다음 기능을 사용할 수 있습니다.

- 회사명 또는 종목코드로 국내 상장사 검색
- 관심 종목 리스트 구성
- 종목별 과거 배당 기준값 조회
- 보유 주수 기준 예상 배당금 계산
- 전년도 배당금 기준과 최근 3년 평균 기준 비교

---

## Goals

이 서버의 1차 목표는 다음과 같습니다.

- 국내 상장사의 기본 회사 정보를 관리한다
- Open DART 기반 배당 관련 데이터를 필요한 종목에 한해 수집한다
- 사용자 입력 주수 기준 예상 배당금을 계산한다
- 프론트엔드가 단순한 API 호출만으로 종목 검색과 배당금 계산 기능을 구현할 수 있도록 지원한다

---

## Main Responsibilities

### 1. Company Data Management
- KRX 상장종목정보 API를 기준으로 현재 상장 종목만 회사 마스터에 저장합니다
- Open DART 고유번호 파일과 조인하여 배당 API 호출에 필요한 `corpCode`를 함께 관리합니다
- 종목코드, 회사명, 시장 구분 등 검색에 필요한 메타데이터를 관리합니다

### 2. Dividend Data Collection
- Open DART의 배당 관련 공시 데이터를 조회합니다
- 사용자가 실제로 조회한 종목 중심으로 데이터를 적재합니다
- 배당 계산에 필요한 값만 정규화하여 저장합니다

### 3. Dividend Calculation
- 전년도 주당배당금 기준 예상 배당금을 계산합니다
- 최근 3년 평균 주당배당금 기준 예상 배당금을 계산합니다
- 사용자가 입력한 보유 주수를 기준으로 계산 결과를 제공합니다

### 4. Data Refresh
- 공시검색을 이용해 배당 관련 변경이 있는 종목만 갱신합니다
- 불필요한 전체 재수집 대신 변경 감지 기반으로 API 호출 수를 줄입니다

---

## Data Source

초기 MVP에서 회사 검색 마스터는 **금융위원회_KRX상장종목정보 API**를 사용하고,
배당 데이터 원천은 **Open DART**를 사용합니다.

주요 활용 대상은 다음과 같습니다.

- KRX상장종목정보 API: 상장 종목 검색 마스터 적재용
- Open DART 고유번호 API: `stockCode -> corpCode` 매핑용
- 배당에 관한 사항 API: 주당배당금 등 계산 기준 데이터 수집용
- 공시검색 API: 변경 공시 감지 및 재수집 대상 판별용

이 프로젝트는 Open DART에서 받은 원본 데이터를 그대로 노출하기보다,
서비스에서 사용하기 쉬운 형태로 정규화하여 저장한 뒤 계산에 활용하는 방식을 전제로 합니다.

---

## MVP Features

### 1. 회사 검색
사용자는 회사명 또는 종목코드로 국내 상장사를 검색할 수 있습니다.

응답 예시:
- 회사명
- 종목코드
- 법인구분

### 2. 관심 종목 추가
사용자는 검색한 회사를 계산 대상 리스트에 추가할 수 있습니다.

초기 MVP에서는 사용자 계정 기반 영구 저장보다
화면 단위의 계산 리스트 관리에 우선순위를 둡니다.

### 3. 종목별 배당 기준값 조회
선택한 종목의 배당 계산 기준값을 조회할 수 있습니다.

예시:
- 전년도 주당배당금
- 최근 3년 평균 주당배당금
- 기준 연도
- 데이터 출처 공시번호

### 4. 예상 배당금 계산
사용자가 입력한 보유 주수를 기준으로 예상 배당금을 계산합니다.

지원 기준:
- 전년도 배당금 기준
- 최근 3년 평균 배당금 기준

응답 예시:
- 기준 주당배당금
- 예상 총 배당금
- 계산 기준 연도
- 데이터 최신화 시각

---

## Out of Scope (MVP)

초기 MVP에서는 아래 기능을 포함하지 않습니다.

- 배당캘린더 조회
- 배당락일 / 지급일 캘린더 제공
- 해외 주식 지원
- 증권사 계좌 자동 연동
- 실제 보유 주식 자동 동기화
- 복잡한 세금 계산
- 알림 기능
- 사용자별 포트폴리오 영구 저장

---

## Data Collection Strategy

MVP 단계에서는 전 종목 배당 데이터를 초기에 일괄 적재하지 않습니다.

대신 아래 전략으로 동작합니다.

### 1. 초기 적재
- KRX 상장종목정보 API에서 현재 상장 종목 목록을 수집합니다
- Open DART 고유번호 파일과 조인하여 `corpCode`가 연결된 회사만 저장합니다
- 종목 검색이 가능하도록 최소 메타데이터를 준비합니다

### 2. 조회 시 적재
- 사용자가 특정 종목을 처음 조회하면 Open DART API를 호출합니다
- 배당 계산에 필요한 데이터를 정규화하여 저장합니다
- 이후 동일 종목 조회 시 저장된 데이터를 우선 사용합니다

### 3. 변경 감지 기반 갱신
- 공시검색 API로 변경 공시를 확인합니다
- 변경이 감지된 종목만 배당 관련 데이터를 다시 수집합니다
- 전체 종목을 매일 재조회하는 방식은 지양합니다

이 방식을 통해 다음 효과를 기대합니다.

- 초기 구축 속도 개선
- Open DART API 호출 수 절감
- 실제 조회 수요가 있는 종목 중심 데이터 축적
- 배당 계산 기능에 필요한 최소 범위부터 안정적으로 확장 가능

---

## Calculation Rules

예상 배당금 계산은 `주당배당금(DPS) * 보유 주수` 방식으로 수행합니다.

### Supported Criteria
- 전년도 배당금 기준
- 최근 3년 평균 배당금 기준

### Example Input
- 종목코드
- 보유 주수
- 계산 기준

### Example Output
- 기준 주당배당금
- 예상 총 배당금
- 기준 연도
- 출처 공시번호

초기 MVP에서는 예상 배당수익률 계산보다
예상 배당금 자체를 정확하게 계산하는 데 우선순위를 둡니다.

---

## Expected API Areas

초기 MVP에서는 다음 영역의 API를 우선 제공합니다.

### Stock APIs
- 회사 검색
- 회사 상세 조회

### Dividend APIs
- 종목별 배당 기준값 조회
- 배당 데이터 동기화 상태 조회

### Calculation APIs
- 예상 배당금 계산
- 기준별 계산 결과 비교

---

## Local Setup

로컬 실행 시 민감 정보와 개인 환경 의존 설정은 프로젝트 루트의 `local.properties`에 둡니다.

공통 설정은 `src/main/resources/application.properties`에서 관리하고,
아래 항목만 `local.properties`에 작성합니다.

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dividend_calendar
spring.datasource.username=postgres
spring.datasource.password=postgres
open-dart.api-key=YOUR_OPEN_DART_API_KEY
krx-listed.service-key=YOUR_KRX_LISTED_SERVICE_KEY
market-quote.provider=fallback
market-quote.app-key=
market-quote.app-secret=
```

설명:
- `spring.datasource.url`: 로컬 PostgreSQL 접속 주소
- `spring.datasource.username`: 로컬 DB 계정
- `spring.datasource.password`: 로컬 DB 비밀번호
- `open-dart.api-key`: Open DART API 키
- `krx-listed.service-key`: 공공데이터포털 KRX상장종목정보 서비스 키
- `market-quote.provider`: 현재가 소스 (`fallback` 또는 `kis`)
- `market-quote.app-key`: 한국투자 Open API 앱키
- `market-quote.app-secret`: 한국투자 Open API 앱시크릿

`local.properties`는 `.gitignore`에 포함되어 있으므로 Git에 올라가지 않습니다.

로컬 PostgreSQL은 아래 명령으로 실행할 수 있습니다.

```bash
docker compose up -d
```

애플리케이션 실행 후 연결 확인:
- DB 확인: `http://localhost:8080/api/debug/db/ping`
- Open DART 확인: `http://localhost:8080/open-dart-debug.html`

---

## Available URLs

현재 프로젝트에서 바로 사용할 수 있는 페이지와 API는 아래와 같습니다.

### Pages
- 실제 페이지: `http://localhost:8080/`
- 회사 검색 디버그: `http://localhost:8080/stock-search-debug.html`
- Open DART 디버그: `http://localhost:8080/open-dart-debug.html`

### Debug APIs
- DB 연결 확인: `GET /api/debug/db/ping`
- 상장사 회사 마스터 sync: `GET /api/debug/stocks/sync`
- 상장사 회사 마스터 일부 sync: `GET /api/debug/stocks/sync?limit=20`
- 특정 회사만 회사 마스터 sync: `GET /api/debug/stocks/sync?query=삼성전자`
- 회사 검색 디버그: `GET /api/debug/stocks/search?query=삼성&limit=20`
- 단건 배당 raw/snapshot 적재: `GET /api/debug/open-dart/dividends?corpCode={corpCode}&businessYear=2025&reportCode=11011`
- 배치 배당 raw/snapshot 적재: `GET /api/debug/open-dart/dividends/batch?businessYear=2025&reportCode=11011&limit=20`

### Production APIs
- 회사 검색: `GET /api/stocks?query=삼성&limit=20`
- 회사 배당 snapshot 조회: `GET /api/companies/{corpCode}/dividend`
- 회사 개요 조회: `GET /api/companies/{corpCode}/overview`

### Maintenance Note
- 앞으로 URL이 추가되거나 변경되면 이 섹션을 기준으로 같이 업데이트합니다.

## TODO

- 한국투자 Open API 연동으로 실제 현재가 조회 연결

---

## Suggested Project Structure

```text
src/main/kotlin/...
├── common
├── config
├── stock
│   ├── controller
│   ├── service
│   ├── repository
│   ├── domain
│   └── dto
├── dividend
│   ├── controller
│   ├── service
│   ├── repository
│   ├── domain
│   └── dto
├── calculation
│   ├── controller
│   ├── service
│   └── dto
├── dart
│   ├── client
│   ├── service
│   └── dto
└── sync
    ├── scheduler
    ├── service
    └── domain
```
