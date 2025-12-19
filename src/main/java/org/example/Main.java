package org.example;

import org.example.model.Group;
import org.example.model.Hookah;
import org.example.model.Visitor;
import org.example.service.HookahBarService;
import org.example.state.impl.FreeStateImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Main {
  public static void main(String[] args) {
    int hookahCount = 5;
    int inside = 3;
    int visitors = 20;
    int friendsGroups = 5;
    int groupSize = 3;

    List<Hookah> hookahs = new ArrayList<>();
    for (int i = 1; i <= hookahCount; i++) {
      hookahs.add(new Hookah(i, FreeStateImpl.getInstance()));
    }
    HookahBarService service = new HookahBarService(hookahs, inside);

    try (ExecutorService executor = Executors.newFixedThreadPool(visitors + friendsGroups)) {
      List<Future<Void>> futures = new ArrayList<>();
      int visitorCounter = 1;

      for (int g = 1; g <= friendsGroups; g++) {
        List<Visitor> groupMembers = new ArrayList<>();
        for (int m = 1; m <= groupSize; m++) {
          groupMembers.add(new Visitor("Группа-" + g + "-Участник-" + m, service, 5));
          visitorCounter++;
        }
        Group group = new Group("Группа-" + g, groupMembers, service, 5);
        futures.add(executor.submit(group));
      }

      for (; visitorCounter <= visitors + friendsGroups * groupSize; visitorCounter++) {
        Visitor v = new Visitor("Посетитель-" + visitorCounter, service, 5);
        futures.add(executor.submit(v));
      }

      for (Future<Void> f : futures) {
        try {
          f.get();
        } catch (InterruptedException | ExecutionException e) {
          throw new RuntimeException(e);
        }
      }
      executor.shutdown();
    }
  }
}