output "instance_public_ip" {
  description = "IP publica del EC2"
  value       = aws_instance.cotizaviaje.public_ip
}

output "application_url" {
  description = "URL de la aplicacion"
  value       = "https://${var.domain}"
}

output "jenkins_url" {
  description = "URL de Jenkins"
  value       = "http://${aws_instance.cotizaviaje.public_ip}:8080"
}
