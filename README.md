# Translation Plugin

IntelliJ IDEA용 번역 플러그인입니다. Gemini API를 활용하여 텍스트와 Markdown 문서를 번역합니다.

## 주요 기능

- **다국어 번역**: Korean, English, Japanese, Chinese 지원
- **Markdown 지원**: Markdown 서식 유지하여 번역
- **캐시 기능**: 중복 번역 캐시로 API 호출 최소화 (7일 TTL)
- **번역 히스토리**: 이전 번역 기록 저장 및 네비게이션

## 설치

1. Releases에서 `Translation Plugin-1.0.0.zip` 다운로드
2. IntelliJ IDEA에서 `Settings > Plugins > Install Plugin from Disk`
3. 플러그인 재시작

## 설정

1. `Settings > Tools > Translation` 열기
2. Gemini API Key 입력 (https://aistudio.google.com/apikey 에서 발급)
3. 필요시 캐시 디렉토리 경로 변경

## 사용법

1. 번역할 텍스트 선택 또는 파일 열기
2. 대상 언어 선택 (Korean, English, Japanese, Chinese)
3. `Translate` 버튼 클릭
4. `<`, `>` 버튼으로 번역 히스토리 탐색

## 프로젝트 구조

```
src/
├── main/java/com/wzd/plugin/
│   ├── service/
│   │   ├── TranslationService.java      # 번역 및 언어 감지
│   │   ├── TranslationCacheService.java # 캐시 관리
│   │   ├── TranslationHistoryService.java # 히스토리 관리
│   │   └── TranslationSettings.java     # 설정 관리
│   └── ui/
│       ├── TranslationPanel.java        # 메인 패널
│       ├── TranslationSettingsConfigurable.java # 설정 UI
│       └── TranslationToolWindowFactory.java # 도구 창 팩토리
└── test/
    └── java/com/wzd/plugin/
        ├── service/ # 서비스 테스트
        └── ui/      # UI 테스트
```

## 개발

### 빌드

```bash
./gradlew build
./gradlew test
```

### 테스트

```bash
./gradlew test
./gradlew jacocoTestReport  # Coverage 리포트
```

## 라이선스

MIT License