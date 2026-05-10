//package com.chat.bot.runner;
//
//import java.io.File;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import com.chat.bot.service.impl.RagIngestionService;
//
//@Component
//public class DataLoader implements CommandLineRunner {
//
//	@Autowired
//	private RagIngestionService service;
//
//	@Override
//	public void run(String... args) throws Exception {
//		
//		File file = new File("D:/AuditOnlineUserManual.pdf");
//
//		System.err.println(file.exists());
//
//	//	service.ingest("D:/AuditOnlineUserManual.pdf");
//	}
//}