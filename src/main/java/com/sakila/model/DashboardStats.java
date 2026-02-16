package com.sakila.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardStats {
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private int totalInventory;
    private int overdueRentalCount;

    private Map<String, BigDecimal> revenueByCategory = new LinkedHashMap<>();
    private Map<String, Integer> filmsByRating = new LinkedHashMap<>();
    private Map<String, Integer> mostRentedFilms = new LinkedHashMap<>();
    private Map<String, BigDecimal> revenueByStore = new LinkedHashMap<>();

    private List<String[]> topPayingCustomers = List.of();
    private List<String[]> overdueRentals = List.of();
    private List<String[]> stockByStore = List.of();

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }

    public int getTotalInventory() { return totalInventory; }
    public void setTotalInventory(int totalInventory) { this.totalInventory = totalInventory; }

    public int getOverdueRentalCount() { return overdueRentalCount; }
    public void setOverdueRentalCount(int overdueRentalCount) { this.overdueRentalCount = overdueRentalCount; }

    public Map<String, BigDecimal> getRevenueByCategory() { return revenueByCategory; }
    public void setRevenueByCategory(Map<String, BigDecimal> revenueByCategory) { this.revenueByCategory = revenueByCategory; }

    public Map<String, Integer> getFilmsByRating() { return filmsByRating; }
    public void setFilmsByRating(Map<String, Integer> filmsByRating) { this.filmsByRating = filmsByRating; }

    public Map<String, Integer> getMostRentedFilms() { return mostRentedFilms; }
    public void setMostRentedFilms(Map<String, Integer> mostRentedFilms) { this.mostRentedFilms = mostRentedFilms; }

    public Map<String, BigDecimal> getRevenueByStore() { return revenueByStore; }
    public void setRevenueByStore(Map<String, BigDecimal> revenueByStore) { this.revenueByStore = revenueByStore; }

    public List<String[]> getTopPayingCustomers() { return topPayingCustomers; }
    public void setTopPayingCustomers(List<String[]> topPayingCustomers) { this.topPayingCustomers = topPayingCustomers; }

    public List<String[]> getOverdueRentals() { return overdueRentals; }
    public void setOverdueRentals(List<String[]> overdueRentals) { this.overdueRentals = overdueRentals; }

    public List<String[]> getStockByStore() { return stockByStore; }
    public void setStockByStore(List<String[]> stockByStore) { this.stockByStore = stockByStore; }
}
