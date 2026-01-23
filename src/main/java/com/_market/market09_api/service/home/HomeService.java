package com._market.market09_api.service.home;

import com._market.market09_api.repository.home.HomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static java.lang.Math.clamp;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HomeService {

    private final HomeRepository homeRepository;

    public List<HomeRepository.PopularCard> getPopular(Integer size){
        int limit = (size == null) ? 20 : Math.min(Math.max(size, 1), 50);
        return homeRepository.findPopular(limit);
    }

    public List<HomeRepository.TrendingCard> getTrending(Integer size, Integer hours){
        int limit = (size == null) ? 20 : Math.min(Math.max(size, 1), 50);

        int h = (hours == null) ? 1 : hours;
        if (h != 1 && h != 3) h = 1;

        return homeRepository.findTrending(limit,h);
    }

    public List<HomeRepository.VerifiedNewCard> getVerifiedNew(Integer size){
        int limit = (size == null) ? 20 : Math.min(Math.max(size, 1), 50);
        return homeRepository.findVerifiedNew(limit);
    }
}
