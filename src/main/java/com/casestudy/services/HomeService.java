package com.casestudy.services;

import com.casestudy.modals.Home;
import com.casestudy.modals.HomeCategory;

import java.util.List;

public interface HomeService {
    Home createHomePageData(List<HomeCategory> allCategories);
}
