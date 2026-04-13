import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { JobResponseDto } from '../../core/services/job/job';

@Component({
  selector: 'app-job-card',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './job-card.html',
  styleUrl: './job-card.css'
})
export class JobCard {
  @Input() job!: JobResponseDto;
}
