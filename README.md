# Brightness

Paper Pro 화면 밝기 및 색온도를 조절하는 경량 앱.

## 기능

- **밝기 조절** - 15단계 세그먼트 바로 화면 밝기를 조절 (`Settings.System.SCREEN_BRIGHTNESS` 사용)
- **색온도 조절** - 10단계 세그먼트 바로 프론트라이트 색온도를 조절 (루트 권한으로 `/sys` 경로에 직접 기록)
- **터치 & 드래그** - 세그먼트 바를 터치하거나 드래그하여 빠르게 값 변경 가능
- **+/- 버튼** - 단계별 미세 조절 지원
- **다이얼로그 스타일 UI** - 팝업 형태로 빠르게 열고 닫기

## 구조

```
com.everythingis.molru.brightness
├── MainActivity.java          # 메인 액티비티 (다이얼로그 테마)
├── BrightnessController.java  # 시스템 밝기 제어 (15단계, 0~255 매핑)
├── ColorTempController.java   # 색온도 제어 (10단계, 디바운스 적용)
├── SegmentBarHelper.java      # 세그먼트 바 UI 생성/터치 처리
└── RootCommandHelper.java     # su 명령어 실행 유틸리티
```

## 요구 사항

- Android 4.4 (API 19) 이상
- `WRITE_SETTINGS` 권한 (밝기 조절)
- 루트 권한 (색온도 조절)

## 빌드

```bash
./gradlew assembleRelease
```
