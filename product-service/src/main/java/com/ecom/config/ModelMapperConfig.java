package com.ecom.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration.AccessLevel;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        // Corrected: Instantiate the actual ModelMapper class
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT) // Matches properties exactly by name
                .setFieldMatchingEnabled(true)                  // Matches private fields directly
                .setFieldAccessLevel(AccessLevel.PRIVATE)       // Grants access to private members
                .setSkipNullEnabled(true);                      // Skips patching properties if source is null

        return modelMapper;
    }
}
