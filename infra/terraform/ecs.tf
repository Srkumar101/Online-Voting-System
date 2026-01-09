// ECS Fargate skeleton: cluster, task definition (placeholders)
resource "aws_ecs_cluster" "this" {
  name = "${var.project}-ecs-cluster"
}

// ECR repositories for services
resource "aws_ecr_repository" "services" {
  for_each = toset(["auth-service","voter-service","election-service","vote-service","fraud-service","audit-service"])
  name = "${var.project}/${each.value}"
}

// Task definitions for each service using var.images map
locals {
  service_names = ["auth-service","voter-service","election-service","vote-service","fraud-service","audit-service"]
}

resource "aws_iam_role" "ecs_task_execution" {
  name = "${var.project}-ecs-task-exec"
  assume_role_policy = data.aws_iam_policy_document.ecs_task_assume_role.json
}

data "aws_iam_policy_document" "ecs_task_assume_role" {
  statement {
    actions = ["sts:AssumeRole"]
    principals {
      type = "Service"
      identifiers = ["ecs-tasks.amazonaws.com"]
    }
  }
}

resource "aws_iam_role_policy_attachment" "ecs_task_exec_attach" {
  role       = aws_iam_role.ecs_task_execution.name
  policy_arn = "arn:aws:iam::aws:policy/service-role/AmazonECSTaskExecutionRolePolicy"
}

resource "aws_ecs_task_definition" "service_task" {
  for_each = toset(local.service_names)
  family                   = "${var.project}-${each.key}"
  network_mode             = "awsvpc"
  requires_compatibilities = ["FARGATE"]
  cpu                      = var.task_cpu
  memory                   = var.task_memory
  execution_role_arn       = aws_iam_role.ecs_task_execution.arn

  container_definitions = jsonencode([
    {
      name      = each.key
      image     = lookup(var.images, each.key, "REPLACE_ME")
      essential = true
      portMappings = [
        {
          containerPort = lookup(var.service_port, each.key, 8080)
          hostPort      = lookup(var.service_port, each.key, 8080)
          protocol      = "tcp"
        }
      ]
      logConfiguration = {
        logDriver = "awslogs"
        options = {
          awslogs-group         = "/ecs/${var.project}/${each.key}"
          awslogs-region        = var.aws_region
          awslogs-stream-prefix = each.key
        }
      }
      environment = concat(
        [for k, v in var.common_env : { name = k, value = v }],
        [for k, v in lookup(var.service_env, each.key, {}) : { name = k, value = v }]
      )
      secrets = [for k, v in lookup(var.service_secrets, each.key, {}) : { name = k, valueFrom = v }]
    }
  ])
}

resource "aws_ecs_service" "service" {
  for_each            = toset(local.service_names)
  name                = "${var.project}-${each.key}"
  cluster             = aws_ecs_cluster.this.id
  task_definition     = aws_ecs_task_definition.service_task[each.key].arn
  desired_count       = var.desired_count
  launch_type         = "FARGATE"
  platform_version    = "LATEST"

  network_configuration {
    subnets         = module.vpc.private_subnets
    security_groups = [aws_security_group.ecs_sg.id]
    assign_public_ip = false
  }

  load_balancer {
    target_group_arn = aws_lb_target_group.http.arn
    container_name   = each.key
    container_port   = 8080
  }

  depends_on = [aws_lb_listener.https]
}

