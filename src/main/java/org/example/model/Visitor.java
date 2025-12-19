package org.example.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.service.HookahBarService;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

public class Visitor implements Callable<Void> {
  private static final Logger logger = LogManager.getLogger(Visitor.class);

  private final String name;
  private final HookahBarService service;
  private final long smokeTimeSec;

  public Visitor(String name, HookahBarService service, long smokeTimeSec) {
    this.name = name;
    this.service = service;
    this.smokeTimeSec = smokeTimeSec;
  }

  public String getName() {
    return name;
  }

  @Override
  public Void call() throws Exception {
    service.visit(this, smokeTimeSec);
    return null;
  }
}