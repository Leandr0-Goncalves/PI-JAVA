package br.edu.fatec.pijava.exceptions;

public class ApiException extends RuntimeException {
  private final int status;

  public ApiException(int status, String message) {
    super(message);
    this.status = status;
  }

  public int getStatus() {
    return status;
  }

  public static ApiException missing(String message) {
    return new ApiException(404, message);
  }

  public static ApiException invalid(String message) {
    return new ApiException(400, message);
  }

  public static ApiException conflict(String message) {
    return new ApiException(409, message);
  }
}
