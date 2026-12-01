package com.tp.analytics;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@EnableKafkaStreams
@RestController
public class AnalyticsApplication {
    // fenêtre (début) -> {count, total}
    static final Map<String, Map<String, Object>> RESULTS = new ConcurrentHashMap<>();

    public static void main(String[] args) { SpringApplication.run(AnalyticsApplication.class, args); }

    @Bean
    NewTopic ordersTopic() { return TopicBuilder.name("orders").build(); }

    @Bean
    KStream<String, String> ordersStream(StreamsBuilder builder) {
        // valeur = montant de la commande ; on regroupe tout sous la même clé
        KStream<String, String> stream = builder.stream("orders").mapValues(Object::toString)
                .selectKey((k, v) -> "all");
        TimeWindows window = TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5));

        stream.groupByKey().windowedBy(window).count()
                .toStream()
                .foreach((w, c) -> RESULTS.computeIfAbsent(w.window().startTime().toString(), x -> new ConcurrentHashMap<>())
                        .put("count", c));

        stream.groupByKey().windowedBy(window)
                .aggregate(() -> 0.0, (k, v, agg) -> agg + Double.parseDouble(v),
                        Materialized.with(Serdes.String(), Serdes.Double()))
                .toStream()
                .foreach((w, t) -> RESULTS.computeIfAbsent(w.window().startTime().toString(), x -> new ConcurrentHashMap<>())
                        .put("total", t));
        return stream;
    }

    @GetMapping("/analytics")
    public Map<String, Map<String, Object>> analytics() { return new java.util.TreeMap<>(RESULTS); }
}
