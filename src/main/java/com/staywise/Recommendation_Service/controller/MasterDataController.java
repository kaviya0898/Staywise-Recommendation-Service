package com.staywise.Recommendation_Service.controller;

import com.staywise.Recommendation_Service.dto.MasterDataResponse;
import com.staywise.Recommendation_Service.enums.RankingFactor;
import com.staywise.common.dto.enums.ModeOfTransport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("v1/recommendation")
public class MasterDataController {

    private<E extends Enum<E>> List<MasterDataResponse> getMasterData(E[] values)
    {
        return Arrays.stream(values)
                .map(type->new MasterDataResponse(type.name(),
                        formatDisplayName(type.name())))
                .toList();
    }

    private String formatDisplayName(String name) {
        return switch(name)
        {
            case "PG"->"PG";
            default -> name.substring(0,1)+name.substring(1).toLowerCase();
        };
    }

    @GetMapping("/transport")
    public List<MasterDataResponse> getTransport()
    {
        return getMasterData(ModeOfTransport.values());
    }

    @GetMapping("/ranking")
    public List<MasterDataResponse> getRanking()
    {
        return getMasterData(RankingFactor.values());
    }

}
