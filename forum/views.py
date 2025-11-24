from rest_framework.decorators import api_view, permission_classes
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework import status

from .models import Question, Answer
from .serializers import QuestionSerializer, AnswerSerializer


@api_view(['GET'])
def get_questions(request):
    questions = Question.objects.all().order_by('-created_at')
    return Response(QuestionSerializer(questions, many=True).data)


@api_view(['POST'])
@permission_classes([IsAuthenticated])
def create_question(request):
    serializer = QuestionSerializer(data=request.data)
    if serializer.is_valid():
        serializer.save(user=request.user)
        return Response(serializer.data, status=201)
    return Response(serializer.errors, status=400)


@api_view(['GET'])
def get_answers(request, id):
    answers = Answer.objects.filter(question_id=id)
    return Response(AnswerSerializer(answers, many=True).data)


@api_view(['POST'])
@permission_classes([IsAuthenticated])
def create_answer(request, id):
    question = Question.objects.get(id=id)
    serializer = AnswerSerializer(data=request.data)
    if serializer.is_valid():
        serializer.save(user=request.user, question=question)
        return Response(serializer.data, status=201)
    return Response(serializer.errors, status=400)
