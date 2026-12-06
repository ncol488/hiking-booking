import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AdminHikers } from './admin-hikers';

describe('AdminHikers', () => {
  let component: AdminHikers;
  let fixture: ComponentFixture<AdminHikers>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminHikers],
    }).compileComponents();

    fixture = TestBed.createComponent(AdminHikers);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
