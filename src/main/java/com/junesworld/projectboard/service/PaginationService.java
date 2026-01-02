package com.junesworld.projectboard.service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.IntStream;

@Service
public class PaginationService {
    // 현재 페이지 번호와 총 페이지 수를 주면, 페이징 바 리스트를 만들어준다.
    // 고정 상태값
    private static final int BAR_LENGTH = 5;

    // 숫자 리스트르 받아서 view에서 bar로 그림
    public List<Integer> getPaginationBarNumbers(int currentPageNumber, int totalPages) {

        int startNumber = Math.max(currentPageNumber - (BAR_LENGTH / 2), 0);
        int endNumber = Math.min(startNumber + BAR_LENGTH, totalPages);

        return IntStream.range(startNumber, endNumber).boxed().toList();
    }

    // 원한다면 Bar길이 조회
    public int currentBarLength() {
        return BAR_LENGTH;
    }
}
