import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [FormsModule],
  selector: 'app-cancelhike',
  styleUrl: './cancelhike.css',
  templateUrl: './cancelhike.html',
})
export class CancelHike {
  hikeId = "";
  message = "";
  loading = false;
  reason = "";
  hikes = [
      { id: 'PASTE-PINK-LAKE-UUID', title: 'Pink Lake Hike'}
  ];

  cancelHike():void{
    this.message = "";
    }
  }
