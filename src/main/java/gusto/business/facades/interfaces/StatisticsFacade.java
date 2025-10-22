package gusto.business.facades.interfaces;

import gusto.business.models.StatisticsDetailModel;
import gusto.business.models.StatisticsListModel;

import java.util.List;

public interface StatisticsFacade {
    List<StatisticsListModel> getRecipeCountByCategory();

    StatisticsDetailModel getStatisticsDetail();
}
