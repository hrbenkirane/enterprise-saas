import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';
import { LoginRequest, LoginResponse } from '../models/user.model';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should initially not be authenticated', () => {
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.currentUser()).toBeNull();
  });

  it('should login and store token', () => {
    const loginRequest: LoginRequest = { username: 'admin', password: 'password' };
    const loginResponse: LoginResponse = {
      token: 'jwt-token-123',
      username: 'admin',
      role: 'ADMIN',
    };

    service.login(loginRequest).subscribe((response) => {
      expect(response.token).toBe('jwt-token-123');
      expect(service.isAuthenticated()).toBeTrue();
      expect(service.username()).toBe('admin');
      expect(service.userRole()).toBe('ADMIN');
      expect(service.isAdmin()).toBeTrue();
    });

    const req = httpMock.expectOne('http://localhost:9080/api/auth/login');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(loginRequest);
    req.flush(loginResponse);
  });

  it('should store token in localStorage on login', () => {
    const loginRequest: LoginRequest = { username: 'user', password: 'pass' };
    const loginResponse: LoginResponse = {
      token: 'my-token',
      username: 'user',
      role: 'USER',
    };

    service.login(loginRequest).subscribe(() => {
      expect(localStorage.getItem('auth_token')).toBe('my-token');
      expect(service.getToken()).toBe('my-token');
    });

    const req = httpMock.expectOne('http://localhost:9080/api/auth/login');
    req.flush(loginResponse);
  });

  it('should logout and clear state', () => {
    // Simulate logged-in state
    localStorage.setItem('auth_token', 'token');
    localStorage.setItem('auth_user', JSON.stringify({ username: 'admin', role: 'ADMIN', token: 'token' }));

    service.logout();

    expect(service.isAuthenticated()).toBeFalse();
    expect(service.currentUser()).toBeNull();
    expect(localStorage.getItem('auth_token')).toBeNull();
  });

  it('should check roles correctly', () => {
    const loginRequest: LoginRequest = { username: 'admin', password: 'pass' };
    const loginResponse: LoginResponse = {
      token: 'token',
      username: 'admin',
      role: 'ADMIN',
    };

    service.login(loginRequest).subscribe(() => {
      expect(service.hasRole('ADMIN')).toBeTrue();
      expect(service.hasRole('USER')).toBeFalse();
      expect(service.hasRole('ADMIN', 'USER')).toBeTrue();
    });

    const req = httpMock.expectOne('http://localhost:9080/api/auth/login');
    req.flush(loginResponse);
  });

  it('should register a new user', () => {
    const registerRequest = {
      username: 'newuser',
      password: 'password123',
      email: 'new@example.com',
      role: 'USER',
    };

    service.register(registerRequest).subscribe();

    const req = httpMock.expectOne('http://localhost:9080/api/auth/register');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(registerRequest);
    req.flush({});
  });

  it('should return isViewer correctly', () => {
    const loginRequest: LoginRequest = { username: 'viewer', password: 'pass' };
    const loginResponse: LoginResponse = {
      token: 'token',
      username: 'viewer',
      role: 'VIEWER',
    };

    service.login(loginRequest).subscribe(() => {
      expect(service.isViewer()).toBeTrue();
      expect(service.isAdmin()).toBeFalse();
    });

    const req = httpMock.expectOne('http://localhost:9080/api/auth/login');
    req.flush(loginResponse);
  });
});
