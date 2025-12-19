package org.example.model;

import org.example.state.HookahState;

public class Hookah {
  private final int id;
  private HookahState state;

  public int getId() {
    return id;
  }

  public HookahState getState() {
    return state;
  }

  public void setState(HookahState state) {
    this.state = state;
  }

  public Hookah(int id, HookahState state) {
    this.id = id;
    this.state = state;
  }
}