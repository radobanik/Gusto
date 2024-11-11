package gusto.BL.facades.interfaces;

import gusto.BL.models.StatisticsDetailModel;
import gusto.BL.models.StatisticsListModel;

import java.util.List;

public interface IStatisticsFacade {
    List<StatisticsListModel> getRecipeCountByCategory();

    StatisticsDetailModel getStatisticsDetail();
}
