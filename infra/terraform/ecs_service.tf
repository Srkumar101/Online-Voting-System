// ECS cluster, task definitions and service (skeleton). Replace image placeholders with actual ECR image URIs.
resource "aws_ecs_cluster" "cluster" {
  name = "${var.project}-cluster"
}

resource "aws_cloudwatch_log_group" "service_logs" {
  name              = "/${var.project}/services"
  retention_in_days = 14
}

// Example task definition for vote-service (repeat for other services or templatize)
resource "aws_ecs_task_definition" "vote" {
  family                   = "vote-service"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = "256"
  memory                   = "512"
  execution_role_arn       = aws_iam_role.ecs_task_execution.arn
  task_role_arn            = aws_iam_role.ecs_task.arn

  container_definitions = jsonencode([
    {
      name = "vote-service"
      image = var.images["vote-service"]
      portMappings = [{ containerPort = 8081 }]
      environment = [
        { name = "SPRING_DATASOURCE_URL", value = var.rds_endpoint }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          awslogs-group = aws_cloudwatch_log_group.service_logs.name
          awslogs-region = var.region
          awslogs-stream-prefix = "vote"
        }
      }
    }
  ])
}

resource "aws_ecs_service" "vote" {
  name            = "vote-service"
  cluster         = aws_ecs_cluster.cluster.id
  task_definition = aws_ecs_task_definition.vote.arn
  desired_count   = 2
  launch_type     = "FARGATE"
  network_configuration {
    subnets = module.vpc.private_subnets
    assign_public_ip = false
    security_groups = []
  }
  load_balancer {
    target_group_arn = aws_lb_target_group.ecs_tg.arn
    container_name   = "vote-service"
    container_port   = 8081
  }
}

// NOTE: replicate task definitions and services for other microservices or convert to module to avoid duplication.
