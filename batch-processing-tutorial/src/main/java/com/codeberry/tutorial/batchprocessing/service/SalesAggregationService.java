package com.codeberry.tutorial.batchprocessing.service;

/**
 * 顧客売上集計に関する業務ロジックを定義するインターフェース
 */
public interface SalesAggregationService {

    /**
     * 最新の売上データを集計し、出力処理を行う.
     */
    void aggregateSales();
}
