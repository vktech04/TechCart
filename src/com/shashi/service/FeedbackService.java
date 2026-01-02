package com.shashi.service;

import java.util.List;
import com.shashi.beans.FeedbackBean;

public interface FeedbackService {

    public boolean addFeedback(FeedbackBean feedback);

    public List<FeedbackBean> getAllFeedback();
}
