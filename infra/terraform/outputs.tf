output "vpc_id" {
  value = module.vpc.vpc_id
}

output "alb_dns" {
  value = aws_lb.alb.dns_name
}

output "ecs_cluster" {
  value = aws_ecs_cluster.this.id
}

output "ecr_repos" {
  value = { for k, r in aws_ecr_repository.services : k => r.repository_url }
}

output "service_tasks" {
  value = { for k, t in aws_ecs_task_definition.service_task : k => t.arn }
}

output "ecr_repositories" {
  value = { for k, v in aws_ecr_repository.services : k => v.repository_url }
}
