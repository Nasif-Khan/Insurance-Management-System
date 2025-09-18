
import { Component, OnInit } from '@angular/core';
import { Header } from './header/header';

import { Footer } from './footer/footer';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-home',
  imports: [RouterModule, Footer],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home implements OnInit{

  fullText = "Manage customers, agents, policies, and claims efficiently in one place.";
  typedText = "";
  index = 0;

  ngOnInit(): void {
    this.typeEffect();
  }

  typeEffect() {
    if (this.index < this.fullText.length) {
      this.typedText += this.fullText.charAt(this.index);
      this.index++;
      setTimeout(() => this.typeEffect(), 50);
    }
  }

  ngAfterViewInit() {
  const counters = document.querySelectorAll<HTMLElement>('.counter');
  const speed = 100; // smaller = faster
  let animated = false; // prevent double animation

  const animate = (counter: HTMLElement) => {
    const target = +counter.getAttribute('data-target')!;
    let count = 0;

    const updateCount = () => {
      const increment = Math.ceil(target / speed);
      count += increment;

      if (count < target) {
        counter.innerText = count.toString();
        requestAnimationFrame(updateCount);
      } else {
        counter.innerText = target.toString();
      }
    };

    updateCount();
  };

  const runAnimation = () => {
    if (!animated) {
      counters.forEach(counter => animate(counter));
      animated = true; // run only once
    }
  };

  // --- IntersectionObserver for scroll ---
  const observer = new IntersectionObserver(
    entries => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          runAnimation();
          observer.disconnect(); // stop observing after animation
        }
      });
    },
    { threshold: 0.5 }
  );

  const statsSection = document.querySelector('#stats');
  if (statsSection) observer.observe(statsSection);

  // --- Check on load (in case already visible) ---
  window.addEventListener('load', () => {
    const rect = statsSection?.getBoundingClientRect();
    if (rect && rect.top < window.innerHeight && rect.bottom >= 0) {
      runAnimation();
      observer.disconnect();
    }
  });
}

}
