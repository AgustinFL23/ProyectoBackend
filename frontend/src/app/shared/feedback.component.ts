import { Component, input, output } from '@angular/core';

@Component({ selector: 'app-feedback', standalone: true, template: `
  @if (loading()) { <div class="loading"><span class="spinner"></span>{{ loadingText() }}</div> }
  @if (error()) { <div class="alert alert-error" role="alert">{{ error() }} <button class="link-button" (click)="retry.emit()">Reintentar</button></div> }
  @if (success()) { <div class="alert alert-success" role="status">{{ success() }}</div> }
` })
export class FeedbackComponent {
  loading = input(false); error = input(''); success = input(''); loadingText = input('Cargando información…'); retry = output<void>();
}

@Component({ selector: 'app-page-title', standalone: true, template: `
  <div class="page-title"><div><p class="eyebrow">{{ eyebrow() }}</p><h1>{{ title() }}</h1><p class="page-description">{{ description() }}</p></div><ng-content/></div>
` })
export class PageTitleComponent {
  title = input.required<string>(); description = input(''); eyebrow = input('Papelería · Gestión');
}
