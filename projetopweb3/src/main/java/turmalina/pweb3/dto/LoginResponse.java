package turmalina.pweb3.dto;

public record LoginResponse(

    String token,
    String tipo,
    long expiresIn

) {}