from django.urls import path
from . import views

urlpatterns = [
    path("questions", views.questions_view),  # GET y POST forum/questions
    path("questions/<int:id>/answers", views.answers_view),  # GET y POST forum/questions/{id}/answers
]
