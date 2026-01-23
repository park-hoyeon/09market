package com._market.market09_api.controller;

import com._market.market09_api.repository.home.HomeRepository;
import com._market.market09_api.service.home.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/home")
public class HomeController {
    private final HomeService homeService;

    @GetMapping("/popular")
    public ResponseEntity<List<HomeRepository.PopularCard>> popular(
            @RequestParam(required = false) Integer size
    ){
        return ResponseEntity.ok(homeService.getPopular(size));
    }

    @GetMapping("/trending")
    public ResponseEntity<List<HomeRepository.TrendingCard>> trending(
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer hours
    ){
        return ResponseEntity.ok(homeService.getTrending(size,hours));
    }

    @GetMapping("/verified-new")
    public ResponseEntity<List<HomeRepository.VerifiedNewCard>> verifiedNew(
            @RequestParam(required = false) Integer size
    ) {
        return ResponseEntity.ok(homeService.getVerifiedNew(size));
    }

}
