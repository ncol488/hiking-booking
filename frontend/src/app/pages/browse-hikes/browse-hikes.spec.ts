import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BrowseHikes } from './browse-hikes';

describe('BrowseHikes', () => {
  let component: BrowseHikes;
  let fixture: ComponentFixture<BrowseHikes>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BrowseHikes],
    }).compileComponents();

    fixture = TestBed.createComponent(BrowseHikes);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
