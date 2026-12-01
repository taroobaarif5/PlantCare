package com.plantcare.service;

import com.plantcare.db.ActivityDao;
import com.plantcare.db.GrowthDao;
import com.plantcare.db.PlantDao;
import com.plantcare.db.ScanDao;
import com.plantcare.model.ActivityLog;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityService {

    private final ActivityDao activityDao;
    private final ScanDao scanDao;
    private final PlantDao plantDao;
    private final GrowthDao growthDao;

    public ActivityService() {
        this.activityDao = new ActivityDao();
        this.scanDao = new ScanDao();
        this.plantDao = new PlantDao();
        this.growthDao = new GrowthDao();
    }

    public void logActivity(int userId, String type, String description) {
        activityDao.log(userId, type, description);
    }

    public List<ActivityLog> getRecentActivities(int userId, int limit) {
        return activityDao.getRecentActivities(userId, limit);
    }

    public List<ActivityLog> searchActivities(int userId, String query, String filter) {
        return activityDao.searchActivities(userId, query, filter);
    }

    /**
     * Obtains real, live database metrics for the user dashboard.
     * Never displays fake statistics.
     */
    public Map<String, Integer> getUserStatistics(int userId) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalScans", scanDao.countScans(userId));
        stats.put("myPlants", plantDao.countPlants(userId));
        stats.put("growthLogs", growthDao.countGrowthRecords(userId));
        stats.put("totalActivities", activityDao.countActivities(userId));
        return stats;
    }
}
