import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Cancelhike } from './cancelhike';

describe('Cancelhike', () => {
  let component: Cancelhike;
  let fixture: ComponentFixture<Cancelhike>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Cancelhike],
    }).compileComponents();

    fixture = TestBed.createComponent(Cancelhike);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
