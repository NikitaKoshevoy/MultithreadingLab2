package org.example.model;

import org.example.service.HookahBarService;

import java.util.List;
import java.util.concurrent.Callable;

public class Group implements Callable<Void> {
  private final String name;
  private final List<Visitor> members;
  private final HookahBarService service;
  private final int smokeTimeSec;

  public Group(String name, List<Visitor> members, HookahBarService service, int smokeTimeSec) {
    this.name = name;
    this.members = members;
    this.service = service;
    this.smokeTimeSec = smokeTimeSec;
  }

  @Override
  public Void call() throws Exception {
    service.visitGroup(this, smokeTimeSec);
    return null;
  }

  public List<Visitor> getMembers() {
    return members;
  }

  public String getName() {
    return name;
  }
}