# OnDot

> 가족이 서로의 안부를 점(dot) 하나로 주고받는 Kotlin Multiplatform 앱

OnDot은 가족 구성원이 짧은 감정 이모지로 현재 상태를 전하고, 서로의 안부와 상태 변화를 확인하는 **가족 안부 커뮤니케이션 앱**입니다. Android와 iOS를 Compose Multiplatform으로 함께 지원합니다.

## 📱 스크린샷

| 온보딩 | 홈 | 우리 |
|:---:|:---:|:---:|
| <img src="docs/01_onboarding.png" width="220"/> | <img src="docs/02_home.png" width="220"/> | <img src="docs/03_family.png" width="220"/> |
| 따뜻한 점 하나, 온점 | "나 잘 있어요" — 탭 한 번 안부 | 우리 3명, 함께하는 중 |

| 흔적 | 구성원 상세 | 안심 알림 |
|:---:|:---:|:---:|
| <img src="docs/04_trace.png" width="220"/> | <img src="docs/05_member.png" width="220"/> | <img src="docs/06_safety_alert.png" width="220"/> |
| 캘린더 기반 상태 기록 | 구성원 상태 + 온점 보내기 | 미응답 안심 알림 설정 |

> Android · iOS 동일 코드베이스 (Kotlin Multiplatform + Compose Multiplatform)

## 소개

- **한 번의 탭으로 안부 전하기** — "잘 있어요 / 괜찮아요 / 그냥 그래요 / 피곤해요 / 아파요 / 보고 싶어요" 6가지 상태 이모지 중 하나를 골라 가족에게 전송합니다.
- **가족 단위 연결** — 초대 코드로 가족을 만들고 구성원을 연결합니다.
- **상태 히스토리(Trace)** — 캘린더로 가족의 지난 상태 기록과 변화를 돌아봅니다.
- **안심 알림** — 방해금지 시간대, 휴식 리마인더, 미응답 안전 알림으로 과하지 않게 서로를 챙깁니다.

## 주요 기능

| 영역 | 내용 |
|------|------|
| 상태 공유 (Home) | 6종 상태 이모지 전송, 가족 구성원의 최신 상태 확인, FCM 푸시 알림 |
| 함께(Us) | 가족 구성원 목록, 주간 참여 현황, 구성원 상세 보기 |
| 기록(Trace) | 캘린더 기반 상태 히스토리 조회 |
| 초대/연결(Invite) | 초대 코드 생성·입력으로 가족 연결 |
| 인증(Auth) | 전화번호 인증 기반 로그인 |
| 더보기(More) | 구성원 관리, 계정 설정, 알림 설정(안전·방해금지·휴식 리마인더), 약관/공지 |

상태 이모지 정의: [`shared/.../model/Status.kt`](shared/src/commonMain/kotlin/com/jie/ondot/model/Status.kt)

## 기술 스택

- **Kotlin Multiplatform** 2.3.0 — Android / iOS 코드 공유
- **Compose Multiplatform** 1.10.0 + Material 3 — 공용 UI
- **Navigation Compose** — 화면 네비게이션
- **Koin** 4.1.1 — 의존성 주입
- **Firebase** (BoM 34.9.0) — Auth, Firestore, Cloud Messaging, Analytics, Crashlytics
- **kotlinx** — Coroutines / Serialization / DateTime, AtomicFU
- **Compottie** — Lottie 애니메이션
- **Napier** — 멀티플랫폼 로깅

전체 버전은 [`gradle/libs.versions.toml`](gradle/libs.versions.toml) 참고.

## 아키텍처

### 모듈 구성

| 모듈 | 역할 |
|------|------|
| `:composeApp` | 공용 UI 레이어 (Compose Multiplatform). `feature/`(home·us·trace·auth·more·invite·main), `base/`(MVI), `component/`, `theme/`, `di/` |
| `:shared` | 도메인·데이터 레이어. `model/`, `repository/`(인터페이스 + 플랫폼별 구현), `usecase/`, `utils/` |
| `:server` | KMP 프로젝트 템플릿의 기본 모듈. 현재 제품에서는 사용하지 않음 |
| `iosApp` | iOS 진입점 (Xcode 프로젝트) |

### MVI 패턴

화면은 `Screen` / `Contract`(UiState·UiSideEffect) / `ViewModel` 3종으로 구성되며, 자체 `Container`(`base/BaseContainer`·`RealContainer`)가 상태와 일회성 이펙트를 관리합니다.

- `UiState` → `StateFlow`로 구독, Compose가 자동 재구성
- `UiSideEffect` → `SharedFlow`로 발행 (토스트·네비게이션 등 일회성)
- KMP 동시성은 `Mutex` + AtomicFU로 보호

기반 클래스: [`composeApp/.../base/`](composeApp/src/commonMain/kotlin/com/jie/ondot/base/)

### 데이터

- 인증·데이터·메시징은 **Firebase**(Auth / Firestore / FCM)를 사용합니다.
- `:shared`의 `repository/` 인터페이스를 플랫폼별 구현(`*.android.kt` / `*.ios.kt`)으로 분리하고 Koin `platformModule`에서 주입합니다.

### 플랫폼 분기 (expect/actual)

| 대상 | Android | iOS |
|------|---------|-----|
| `PhoneUsageTracker` (스크린 타임) | `UsageStatsManager` 기반 구현 | 미구현 스텁 |
| `BackHandlerWrapper` | `BackHandler` | no-op |
| `WebView` | `android.webkit.WebView` | `WKWebView` |
| Firebase Repository 구현 | Firebase Android SDK | CocoaPods Firebase |

## 프로젝트 구조

```
OnDot/
├── composeApp/      # Compose Multiplatform UI (Android · iOS 공용)
│   ├── commonMain/  # feature, base(MVI), component, theme, di, App.kt
│   ├── androidMain/ # MainActivity, FCM, WebView/BackHandler actual
│   └── iosMain/     # MainViewController, KoinInitializer
├── shared/          # 도메인·데이터 (model, repository, usecase, utils)
├── server/          # Ktor 서버
├── iosApp/          # Xcode 프로젝트
└── gradle/          # 버전 카탈로그(libs.versions.toml)
```

## 시작하기

### 요구 사항

- Android Studio (최신), JDK 17+
- Xcode (iOS 빌드 시), CocoaPods
- Firebase 프로젝트 설정 파일
  - Android: `composeApp/google-services.json`
  - iOS: `iosApp`에 `GoogleService-Info.plist`

> ⚠️ Firebase 설정 파일이 없으면 빌드/실행이 실패합니다. 설정 파일은 저장소에 커밋하지 마세요.

### Android 실행

```shell
./gradlew :composeApp:assembleDebug      # APK 빌드
./gradlew :composeApp:installDebug       # 연결된 기기/에뮬레이터에 설치
```

- `applicationId` / `namespace`: `com.jie.ondot`
- minSdk 24 · targetSdk 36 · compileSdk 36

### iOS 실행

```shell
cd iosApp
pod install               # 최초 1회
open iosApp.xcworkspace    # Xcode에서 실행
```

- Deployment target: iOS 16.0+ (현재 시뮬레이터 ARM64 타깃)

## 화면 흐름

```
auth → pair(초대/연결) → main
                          ├─ Home (상태 전송)
                          ├─ Us (가족) → us 상세 / us 설정
                          ├─ Trace (기록)
                          └─ More → 구성원 관리 / 계정 설정
                                    / 알림 설정(안전 · 방해금지 · 휴식 리마인더)
                                    / 약관 · 공지
```

네비게이션 정의: [`composeApp/.../App.kt`](composeApp/src/commonMain/kotlin/com/jie/ondot/App.kt)

---

기본 브랜치: `develop` · 패키지: `com.jie.ondot`
