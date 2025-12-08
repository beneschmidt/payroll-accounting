package com.schmidt.benedikt.payroll_accounting.application.auth;

import com.schmidt.benedikt.payroll_accounting.application.auth.login.LoginRequestDto;
import com.schmidt.benedikt.payroll_accounting.application.auth.login.LoginResponseDto;
import com.schmidt.benedikt.payroll_accounting.application.auth.register.RegisterRequestDto;
import com.schmidt.benedikt.payroll_accounting.application.auth.register.RegisterResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Authentication API",
        description = """
                Authentication controller as an entry point to the normal API calls. All timesheet endpoints require authentication.
                Users can authenticate themselves here, which will return a jwt token that can be used for subsequent
                API calls.
                
                To make testing easier, a simple /register call is included to create users for a given
                client, but it does not represent a real world implementation, it's just here to make things easier
                """
)
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Authenticate user and return a JWT token",
            description = """
                    Authenticates a user using username and password.
                    If the credentials are valid, a JWT access token is returned.
                    The token must be used in the `Authorization` header for all protected endpoints:
                    
                        Authorization: Bearer <token>
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User successfully authenticated",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = LoginResponseDto.class),
                            examples = @ExampleObject("""
                                        {
                                          "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                          "tokenType": "Bearer",
                                          "expiresIn": 3600
                                        }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "One or more fields in the request body are invalid",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject("""
                                        {
                                            "status": 400,
                                            "message": "One or more fields in the request body are invalid",
                                            "errors": [
                                                {
                                                    "message": "must not be blank",
                                                    "field": "usrname"
                                                }
                                            ]
                                        }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid credentials",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject("""
                                        {
                                            "status": 401,
                                            "message": "invalid credentials"
                                        }
                                    """)
                    )
            )
    })
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        return authenticationService.login(request);
    }

    /**
     *
     * {@link com.schmidt.benedikt.payroll_accounting.application.timesheet.TimesheetController} api. The given
     * usr-ID can be used for the timesheet
     *
     */
    @PostMapping("/register")
    @Operation(
            summary = "Register a new user account",
            description = """
                        This is a quick dev-runtime-solution to create users in the system that can then use the TimesheetController api.
                        It is NOT intended for productive use, just to make things easier without active database access or a UI. Real users
                        should either be handled directly in the database or follow a stricter UI-based registration.
                    
                    Creates a new user account for the given client.
                    The username must be unique within the specified client.
                    
                    If registration succeeds, a confirmation message is returned.
                    
                    This endpoint does *not* issue a JWT token — the user must login afterward.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User successfully registered",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RegisterResponseDto.class),
                            examples = @ExampleObject("""
                                                {
                                                    "id": 3,
                                                    "client": "google",
                                                    "usrname": "sundar"
                                                }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "One or more fields in the request body are invalid",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject("""
                                        {
                                            "status": 400,
                                            "message": "One or more fields in the request body are invalid",
                                            "errors": [
                                                {
                                                    "message": "must not be blank",
                                                    "field": "usrname"
                                                }
                                            ]
                                        }
                                    """)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "User already exists for this client",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject("""
                                        {
                                          "status": 409,
                                          "message": "A user with this username already exists"
                                        }
                                    """)
                    )
            )
    })
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponseDto register(@Valid @RequestBody RegisterRequestDto request) {
        return authenticationService.register(request.client(), request.usrname(), request.password());
    }
}
