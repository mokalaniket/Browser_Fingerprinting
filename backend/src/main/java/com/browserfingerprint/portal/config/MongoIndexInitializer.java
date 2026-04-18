package com.browserfingerprint.portal.config;

import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.stereotype.Component;

@Component
public class MongoIndexInitializer implements ApplicationRunner {

    private final MongoTemplate mongoTemplate;

    public MongoIndexInitializer(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        IndexOperations indexOps = mongoTemplate.indexOps("guest_sessions");
        List<IndexInfo> indexes = indexOps.getIndexInfo();

        boolean fingerprintIndexExists = false;
        boolean fingerprintIndexIsUnique = false;
        String fingerprintIndexName = null;

        for (IndexInfo indexInfo : indexes) {
            if (indexInfo.getIndexFields().stream().anyMatch(field -> "fingerprintId".equals(field.getKey()))) {
                fingerprintIndexExists = true;
                fingerprintIndexIsUnique = indexInfo.isUnique();
                fingerprintIndexName = indexInfo.getName();
                break;
            }
        }

        if (fingerprintIndexExists && fingerprintIndexIsUnique && fingerprintIndexName != null) {
            indexOps.dropIndex(fingerprintIndexName);
            fingerprintIndexExists = false;
        }

        if (!fingerprintIndexExists) {
            indexOps.ensureIndex(new Index().on("fingerprintId", Direction.ASC));
        }
    }
}
