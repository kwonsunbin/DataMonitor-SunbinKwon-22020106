package org.example;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final List<String> SAMPLE_TITLES = List.of(
        "설계 문서 작성",
        "API 엔드포인트 구현",
        "DB 스키마 확정",
        "단위 테스트 추가",
        "코드 리뷰 반영",
        "배포 스크립트 작성",
        "로그 모니터링 설정",
        "UI 프로토타입 검토",
        "보안 취약점 점검",
        "성능 프로파일링",
        "README 업데이트",
        "의존성 버전 업그레이드"
    );

    public static void main(String[] args) throws InterruptedException {
        TodoRepository repo    = new TodoRepository();
        DataMonitor    monitor = new DataMonitor(repo);

        // 초기 데이터 시딩
        for (int i = 0; i < 5; i++) {
            repo.add(SAMPLE_TITLES.get(i));
        }

        monitor.start();

        // 백그라운드 시뮬레이터: 랜덤하게 데이터 추가/상태 변경/삭제
        ScheduledExecutorService sim = Executors.newSingleThreadScheduledExecutor();
        Random rng = new Random();
        int[] nextTitleIdx = {5};

        sim.scheduleAtFixedRate(() -> {
            int action = rng.nextInt(4);
            switch (action) {
                case 0 -> { // 새 항목 추가
                    if (nextTitleIdx[0] < SAMPLE_TITLES.size()) {
                        repo.add(SAMPLE_TITLES.get(nextTitleIdx[0]++));
                    }
                }
                case 1 -> { // PENDING → IN_PROGRESS
                    repo.findAll().stream()
                        .filter(i -> i.getStatus() == TodoItem.Status.PENDING)
                        .findFirst()
                        .ifPresent(i -> repo.updateStatus(i.getId(), TodoItem.Status.IN_PROGRESS));
                }
                case 2 -> { // IN_PROGRESS → DONE
                    repo.findAll().stream()
                        .filter(i -> i.getStatus() == TodoItem.Status.IN_PROGRESS)
                        .findFirst()
                        .ifPresent(i -> repo.updateStatus(i.getId(), TodoItem.Status.DONE));
                }
                case 3 -> { // DONE 항목 삭제
                    repo.findAll().stream()
                        .filter(i -> i.getStatus() == TodoItem.Status.DONE)
                        .findFirst()
                        .ifPresent(i -> repo.delete(i.getId()));
                }
            }
        }, 2, 2, TimeUnit.SECONDS);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            sim.shutdownNow();
            monitor.stop();
        }));

        Thread.currentThread().join(); // Ctrl+C 까지 대기
    }
}
