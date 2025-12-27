package com.casestudy.services;

import com.casestudy.modals.Seller;
import com.casestudy.modals.SellerReport;

public interface SellerReportService {
    SellerReport getSellerReport(Seller sellerId);
    SellerReport updateSellerReport(SellerReport sellerReport);
}
