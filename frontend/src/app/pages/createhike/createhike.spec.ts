import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CreateHike } from './createhike';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

describe('CreateHike', () => {
  let component: CreateHike;
  let fixture: ComponentFixture<CreateHike>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreateHike],
      providers:[provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(CreateHike);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
