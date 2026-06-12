# DataMonitor

터미널에서 Todo 항목의 상태 변화를 실시간으로 시각화하는 콘솔 모니터링 애플리케이션입니다.

## 실행 화면

```
╔══════════════════════════════════════════════════════════╗
║          DataMonitor — Todo List Console  v1.0           ║
╚══════════════════════════════════════════════════════════╝
  Refreshed at: 2026-06-12 14:30:05

  [ Stats ] Total: 8  │  ⏳ Pending: 3  │  🔄 In Progress: 2  │  ✅ Done: 3

  [████████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░] 38%

  ID    Title                         Status          Created   Updated
  ────────────────────────────────────────────────────────────────────────
  1     설계 문서 작성                ✅ DONE         14:29:50  14:30:02
  2     API 엔드포인트 구현           🔄 IN PROGRESS  14:29:50  14:30:03
  ...
```

## 프로젝트 구조

```
src/main/java/org/example/
├── Main.java             # 진입점, 시뮬레이터 스케줄러
├── DataMonitor.java      # 콘솔 렌더링 (1초 주기 갱신)
├── TodoRepository.java   # 스레드 안전 in-memory 저장소
└── TodoItem.java         # 도메인 모델 (PENDING / IN_PROGRESS / DONE)
```

## 동작 방식

1. 시작 시 5개의 샘플 Todo 항목을 PENDING 상태로 등록합니다.
2. 백그라운드 시뮬레이터가 2초마다 랜덤 이벤트를 발생시킵니다.
   - 새 항목 추가
   - PENDING → IN_PROGRESS 상태 전이
   - IN_PROGRESS → DONE 상태 전이
   - DONE 항목 삭제
3. DataMonitor가 1초마다 화면을 갱신하며 현재 상태를 테이블과 진행률 바로 출력합니다.

## 빌드 및 실행

**요구사항:** JDK 17 이상

```bash
# 빌드
./gradlew build

# 실행
./gradlew run

# 또는 JAR로 실행
./gradlew jar
java -jar build/libs/DataMonitor-SunbinKwon-22020106-1.0-SNAPSHOT.jar
```

종료는 `Ctrl+C`를 누르세요.

## 기술 스택

| 항목 | 내용 |
|------|------|
| 언어 | Java 17+ |
| 빌드 | Gradle (Kotlin DSL) |
| 동시성 | `ConcurrentHashMap`, `AtomicInteger`, `ScheduledExecutorService` |
| 테스트 | JUnit 5 (JUnit BOM 6.0.0) |

## 작성자

- **이름:** 권선빈 (Sunbin Kwon)
- **학번:** 22020106
