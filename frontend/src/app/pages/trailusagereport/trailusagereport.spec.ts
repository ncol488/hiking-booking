import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Trailusagereport } from './trailusagereport';

describe('Trailusagereport', () => {
  let component: Trailusagereport;
  let fixture: ComponentFixture<Trailusagereport>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Trailusagereport],
    }).compileComponents();

    fixture = TestBed.createComponent(Trailusagereport);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
