import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CancelHike } from './cancelhike';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

describe('CancelHike', () => {
  let component: CancelHike;
  let fixture: ComponentFixture<CancelHike>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CancelHike],
      providers:[provideHttpClient(), provideHttpClientTesting()],

    }).compileComponents();

    fixture = TestBed.createComponent(CancelHike);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
