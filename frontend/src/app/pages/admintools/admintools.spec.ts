import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { AdminTools } from './admintools';

describe('AdminTools', () => {
  let component: AdminTools;
  let fixture: ComponentFixture<AdminTools>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminTools],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(AdminTools);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
