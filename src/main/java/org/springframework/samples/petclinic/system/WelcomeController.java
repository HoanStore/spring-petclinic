/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.system;

import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class WelcomeController {

	private final OwnerRepository ownerRepository;

	private final VetRepository vetRepository;

	public WelcomeController(OwnerRepository ownerRepository, VetRepository vetRepository) {
		this.ownerRepository = ownerRepository;
		this.vetRepository = vetRepository;
	}

	@GetMapping("/")
	public String welcome(Model model) {
		// Gather statistics
		long ownerCount = ownerRepository.count();
		long petCount = ownerRepository.countPets();
		long vetCount = vetRepository.count();
		long visitCount = ownerRepository.countVisits();

		// Add to model
		model.addAttribute("ownerCount", ownerCount);
		model.addAttribute("petCount", petCount);
		model.addAttribute("vetCount", vetCount);
		model.addAttribute("visitCount", visitCount);

		return "welcome";
	}

}
