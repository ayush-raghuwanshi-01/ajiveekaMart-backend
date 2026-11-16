package com.mapit.sup.trade.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mapit.sup.trade.entity.FinancialYear;
import com.mapit.sup.trade.repository.FinancialYearRepository;

@RestController
@RequestMapping("/api/financial-year")
public class FinancialYearController {

    @Autowired
    private FinancialYearRepository financialYearRepository;

    @GetMapping("/list")
    public List<FinancialYear> getAllFinancialYears() {
        return financialYearRepository.findAll();
    }
}
