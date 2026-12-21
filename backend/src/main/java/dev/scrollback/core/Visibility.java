package dev.scrollback.core;

/**
 * Who can see the original post.
 *
 * <p>Only PUBLIC content may ever be considered for the optional anonymized relay. UNKNOWN is
 * treated exactly like NON_PUBLIC.
 */
public enum Visibility {
  PUBLIC,
  NON_PUBLIC,
  UNKNOWN;

  public boolean mayLeaveDevice() {
    return this == PUBLIC;
  }
}
