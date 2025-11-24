from django.urls import path
from . import views

urlpatterns = [
    path("questions", views.get_questions),
    path("questions", views.create_question),
    path("questions/<int:id>/answers", views.get_answers),
    path("questions/<int:id>/answers", views.create_answer),
]
