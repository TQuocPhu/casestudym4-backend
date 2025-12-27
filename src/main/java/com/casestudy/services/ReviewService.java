package com.casestudy.services;

import com.casestudy.modals.Product;
import com.casestudy.modals.Review;
import com.casestudy.modals.User;
import com.casestudy.request.CreateReviewRequest;

import java.util.List;

public interface ReviewService {

    Review createReview(CreateReviewRequest request, User user, Product product);

    List<Review> getReviewsByProductId(Long productId);

    Review updateReview(Long reviewId, String reviewText, double reviewRating, Long userId) throws Exception;

    void deleteReview(Long reviewId, Long userId) throws Exception;

    Review getReviewById(Long reviewId);

}
