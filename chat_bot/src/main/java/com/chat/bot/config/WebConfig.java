package com.chat.bot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Override
	public void configureAsyncSupport(AsyncSupportConfigurer configurer) {

		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

		executor.setCorePoolSize(10);

		executor.setMaxPoolSize(20);

		executor.setQueueCapacity(100);

		executor.setThreadNamePrefix("MVC-ASYNC-");

		executor.initialize();

		configurer.setTaskExecutor(executor);

		configurer.setDefaultTimeout(600000);
	}
}