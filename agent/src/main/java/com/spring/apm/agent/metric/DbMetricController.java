package com.spring.apm.agent.metric;


import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class DbMetricController implements MetricController {
    private String configFile = "mybatis-config.xml";
    private static SqlSessionFactory sqlSessionFactory;
    private static final BlockingQueue<ApiMetric> metricsQueue = new LinkedBlockingQueue<>(10000);
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private static final int BATCH_SIZE = 100;
    private static final long FLUSH_INTERVAL_MS = 5000;


    public DbMetricController()  {
        try (InputStream inputStream = Resources.getResourceAsStream(configFile)) {
            sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
            scheduler.scheduleAtFixedRate(DbMetricController::flushMetrics,
                    FLUSH_INTERVAL_MS, FLUSH_INTERVAL_MS, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void RecordMetric(ApiMetric metric) {
        if (!metricsQueue.offer(metric)) {
            System.out.println("Metrics queue is full, dropping metrics for "+ metric.getPath());
        }
    }

    private static void flushMetrics() {
        List<ApiMetric> batch = new ArrayList<>(BATCH_SIZE);

        try {
            metricsQueue.drainTo(batch, BATCH_SIZE);
            if (!batch.isEmpty()) {
                try (SqlSession session = sqlSessionFactory.openSession()) {
                    session.getMapper(DbMetricMapper.class).Insert(batch);
                    session.commit();
                } catch (Exception e) {
                    System.out.println("flushMetrics failed: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Error during metrics flush: "+ e.getMessage());
        }
    }
}
