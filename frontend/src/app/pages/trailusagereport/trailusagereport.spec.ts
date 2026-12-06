import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TrailUsageReport } from './trailusagereport';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

describe('TrailUsageReport', () => {
  let component: TrailUsageReport;
  let fixture: ComponentFixture<TrailUsageReport>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TrailUsageReport],
      providers:[provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(TrailUsageReport);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
