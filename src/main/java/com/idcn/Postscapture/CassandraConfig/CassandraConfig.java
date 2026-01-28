//package com.idcn.Postscapture.CassandraConfig;
//
//
//
//import com.datastax.oss.driver.api.core.CqlIdentifier;
//import com.datastax.oss.driver.api.core.CqlSession; // <--- Keep this import
//import com.idcn.Postscapture.Entity.PostscaptureEntity;
//// ... other imports ...
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.cassandra.core.mapping.CassandraMappingContext;
//import org.springframework.data.cassandra.core.mapping.UserTypeResolver; // <--- Keep this import
//import org.springframework.data.cassandra.core.convert.MappingCassandraConverter;
//import org.springframework.data.cassandra.core.convert.CassandraConverter;
//
//@Configuration
//public class CassandraConfig {
//
//    private final CqlIdentifier keyspaceName = CqlIdentifier.fromCql("idcn_externaldatas");
//
//    // 1. Define the UserTypeResolver bean using an Anonymous Class
//    @Bean
//    public UserTypeResolver userTypeResolver(CqlSession cqlSession) {
//        // We use an anonymous implementation to bypass the 'cannot find symbol' error.
//        return new UserTypeResolver() {
//            @Override
//            public com.datastax.oss.driver.api.core.type.UserDefinedType resolveType(CqlIdentifier typeName) {
//                // This is the core logic from DefaultUserTypeResolver:
//                return cqlSession.getMetadata()
//                        .getKeyspace(keyspaceName)
//                        .flatMap(ks -> ks.getUserDefinedType(typeName))
//                        .orElseThrow(() -> new IllegalStateException(
//                                String.format("User type '%s' not found in keyspace '%s'", typeName, keyspaceName)));
//            }
//        };
//    }
//
//    // 2. Define the Mapping Context bean (NO ARGUMENT CONSTRUCTOR)
//    @Bean
//    public CassandraMappingContext cassandraMappingContext() {
//        // ... (existing body for MappingContext remains the same) ...
//        CassandraMappingContext context = new CassandraMappingContext();
//        context.getRequiredPersistentEntity(PostscaptureEntity.MediaRef.class);
//        context.getRequiredPersistentEntity(PostscaptureEntity.MediaRef.class)
//                .getPersistentProperty("mediaTtype")
//                .setColumnName(CqlIdentifier.fromInternal("mediattype"));
//        context.getRequiredPersistentEntity(PostscaptureEntity.MediaRef.class)
//                .getPersistentProperty("mediaUrl")
//                .setColumnName(CqlIdentifier.fromInternal("mediaurl"));
//        return context;
//    }
//
//    // 3. Define the Converter bean
//    @Bean
//    public CassandraConverter cassandraConverter(
//            CassandraMappingContext mappingContext,
//            UserTypeResolver userTypeResolver) { // Spring will now inject our anonymous bean
//
//        MappingCassandraConverter converter = new MappingCassandraConverter(mappingContext);
//        converter.setUserTypeResolver(userTypeResolver);
//        return converter;
//    }
//}