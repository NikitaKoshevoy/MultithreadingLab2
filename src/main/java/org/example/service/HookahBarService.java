package org.example.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.model.Group;
import org.example.model.Hookah;
import org.example.model.Visitor;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class HookahBarService {
  private static final Logger logger = LogManager.getLogger(HookahBarService.class);

  private final List<Hookah> hookahs;
  private final int insideCapacity;

  private final Queue<Visitor> insideQueue = new LinkedList<>();
  private final Queue<Visitor> outsideQueue = new LinkedList<>();

  private final Lock lock = new ReentrantLock();
  private final Condition hookahAvailable = lock.newCondition();
  private final Condition insideSpaceAvailable = lock.newCondition();

  public HookahBarService(List<Hookah> hookahs, int insideCapacity) {
    this.hookahs = hookahs;
    this.insideCapacity = insideCapacity;
  }

  public Hookah acquireHookah(Visitor visitor, long timeoutSeconds) throws InterruptedException {
    lock.lock();
    try {
      long nanos = TimeUnit.SECONDS.toNanos(timeoutSeconds);
      while (true) {
        for (Hookah hookah : hookahs) {
          if (hookah.getState().isFree()) {
            insideQueue.remove(visitor);
            hookah.getState().use(hookah, visitor);
            logger.info(visitor.getName() + " получил кальян #" + hookah.getId());
            return hookah;
          }
        }
        logger.info(visitor.getName() + " ждет свободный кальян...");
        nanos = hookahAvailable.awaitNanos(nanos);
      }
    } finally {
      lock.unlock();
    }
  }

  public void releaseHookah(Hookah hookah, Visitor visitor) {
    lock.lock();
    try {
      hookah.getState().release(hookah);
      logger.info(visitor.getName() + " освободил кальян #" + hookah.getId());
      hookahAvailable.signalAll();
    } finally {
      lock.unlock();
    }
  }

  public void leaveBar(Visitor visitor) {
    lock.lock();
    logger.info(visitor.getName() + " покинул кальянную.");
    insideSpaceAvailable.signalAll();
    lock.unlock();

  }

  public void visit(Visitor visitor, long smokeTimeSec) {
    try {
      enterBarAndWait(visitor);
      Hookah hookah = acquireHookah(visitor, smokeTimeSec);
      if (hookah != null) {
        logger.info(visitor.getName() + " курит кальян #" + hookah.getId());
        TimeUnit.SECONDS.sleep(smokeTimeSec);
        releaseHookah(hookah, visitor);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      logger.warn(visitor.getName() + " был прерван.");
    } finally {
      leaveBar(visitor);
    }
  }

  public void enterBarAndWait(Visitor visitor) throws InterruptedException {
    lock.lock();
    try {
      outsideQueue.add(visitor);
      logger.info(visitor.getName() + " ожидает снаружи.");
      while (!insideQueue.contains(visitor)) {
        if (insideQueue.size() < insideCapacity && outsideQueue.peek() == visitor) {
          outsideQueue.poll();
          insideQueue.add(visitor);
          logger.info(visitor.getName() + " вошел внутрь кальянной.");
          insideSpaceAvailable.signalAll();
        } else {
          insideSpaceAvailable.await();
        }
      }
    } finally {
      lock.unlock();
    }
  }

  public void visitGroup(Group group, int smokeTimeSec) {
    lock.lock();
    try {
      while (insideQueue.size() + group.getMembers().size() > insideCapacity) {
        insideSpaceAvailable.await();
      }
      insideQueue.addAll(group.getMembers());
      logger.info(group.getName() + " вошла внутрь кальянной.");

      Hookah hookah = null;
      while (hookah == null) {
        for (Hookah h : hookahs) {
          if (h.getState().isFree()) {
            h.getState().use(h, null);
            hookah = h;
            break;
          }
        }
        if (hookah == null) {
          hookahAvailable.await();
        }
      }
      insideQueue.removeAll(group.getMembers());
      logger.info(group.getName() + " получила кальян #" + hookah.getId());

      lock.unlock();
      try {
        TimeUnit.SECONDS.sleep(smokeTimeSec);
      } finally {
        lock.lock();
      }


      hookah.getState().release(hookah);
      logger.info(group.getName() + " освободила кальян #" + hookah.getId());
      insideSpaceAvailable.signalAll();
      hookahAvailable.signalAll();
      logger.info(group.getName() + " покинула кальянную.");
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    } finally {
      lock.unlock();
    }
  }
}